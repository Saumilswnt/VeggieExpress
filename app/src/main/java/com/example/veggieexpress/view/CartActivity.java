package com.example.veggieexpress.view;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.veggieexpress.R;
import com.example.veggieexpress.model.CartEntity;
import com.example.veggieexpress.model.Order;
import com.example.veggieexpress.model.Product;
import com.example.veggieexpress.model.SplitBillEntity;
import com.example.veggieexpress.model.PurchaseHistoryEntity;
import com.example.veggieexpress.viewmodel.CartViewModel;
import com.example.veggieexpress.viewmodel.OrderViewModel;
import com.example.veggieexpress.viewmodel.ProductViewModel;
import com.example.veggieexpress.viewmodel.SplitBillViewModel;
import com.example.veggieexpress.viewmodel.PurchaseHistoryViewModel;
import com.example.veggieexpress.utils.ThemeManager;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CartAdapter cartAdapter;
    private TextView tvTotal;
    private Button btnPlaceOrder;
    private CartViewModel cartViewModel;
    private OrderViewModel orderViewModel;
    private ProductViewModel productViewModel;
    private SplitBillViewModel splitBillViewModel;
    private PurchaseHistoryViewModel purchaseHistoryViewModel;
    private List<CartEntity> cartItems = new ArrayList<>();
    private List<Product> products = new ArrayList<>();
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        // Apply seasonal theme
        ThemeManager.FestivalTheme currentTheme = ThemeManager.getCurrentTheme(this);
        findViewById(R.id.mainLayout).setBackgroundColor(currentTheme.getBackgroundColor());

        recyclerView = findViewById(R.id.recyclerViewCart);
        tvTotal = findViewById(R.id.tvCartTotal);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);

        cartAdapter = new CartAdapter(new ArrayList<>(), this::onRemoveItem, this::onQuantityChanged);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(cartAdapter);

        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        splitBillViewModel = new ViewModelProvider(this).get(SplitBillViewModel.class);
        purchaseHistoryViewModel = new ViewModelProvider(this).get(PurchaseHistoryViewModel.class);

        username = getSharedPreferences("user_session", MODE_PRIVATE).getString("username", "");
        if (username.isEmpty()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load all products for pricing
        productViewModel.getAllProducts().observe(this, productList -> {
            products = productList;
            cartAdapter.setProducts(products);
            updateTotal();
        });

        cartViewModel.getCartByUsername(username).observe(this, items -> {
            cartItems = items;
            cartAdapter.setCartItems(items);
            updateTotal();
        });

        btnPlaceOrder.setOnClickListener(v -> showPaymentDialog());
    }

    private void updateTotal() {
        double total = 0;
        for (CartEntity item : cartItems) {
            Product product = findProductById(item.getProductId());
            if (product != null) {
                total += product.getPrice() * item.getQuantity();
            }
        }
        tvTotal.setText("Total: ₹" + String.format("%.2f", total));
    }

    private Product findProductById(int productId) {
        for (Product product : products) {
            if (product.getProductId() == productId) {
                return product;
            }
        }
        return null;
    }

    private void onRemoveItem(CartEntity item) {
        cartViewModel.deleteCartItem(item.getId());
        Toast.makeText(this, "✅ Item removed", Toast.LENGTH_SHORT).show();
    }

    private void onQuantityChanged(CartEntity item, int newQuantity) {
        if (newQuantity <= 0) {
            cartViewModel.deleteCartItem(item.getId());
        } else {
            item.setQuantity(newQuantity);
            cartViewModel.update(item);
        }
        updateTotal();
    }

    private void showPaymentDialog() {
        String[] options = {"UPI", "Cash on Delivery", "Split Bill"};
        new AlertDialog.Builder(this)
            .setTitle("💳 Select Payment Method")
            .setItems(options, (dialog, which) -> {
                if (which == 2) {
                    showSplitBillDialog();
                } else {
                    placeOrder(options[which], null);
                }
            })
            .show();
    }

    private void showSplitBillDialog() {
        final EditText input = new EditText(this);
        input.setHint("Number of people");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this)
            .setTitle("💰 Split Bill")
            .setMessage("Enter number of people to split the bill:")
            .setView(input)
            .setPositiveButton("Split", (dialog, which) -> {
                String val = input.getText().toString();
                if (!val.isEmpty()) {
                    int numPeople = Integer.parseInt(val);
                    if (numPeople > 1 && !cartItems.isEmpty()) {
                        double total = calculateTotal();
                        double share = total / numPeople;
                        try {
                            JSONObject splitInfo = new JSONObject();
                            splitInfo.put("numPeople", numPeople);
                            splitInfo.put("share", share);
                            placeOrder("Split Bill", splitInfo.toString());
                        } catch (Exception e) { e.printStackTrace(); }
                    } else {
                        Toast.makeText(this, "Enter at least 2 people", Toast.LENGTH_SHORT).show();
                    }
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private double calculateTotal() {
        double total = 0;
        for (CartEntity item : cartItems) {
            Product product = findProductById(item.getProductId());
            if (product != null) {
                total += product.getPrice() * item.getQuantity();
            }
        }
        return total;
    }

    private void placeOrder(String paymentMode, String splitInfo) {
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }
        
        double totalAmount = calculateTotal();
        
        Order order = new Order();
        order.setUsername(username);
        order.setTotalAmount(totalAmount);
        order.setPaymentMode(paymentMode);
        order.setTimestamp(System.currentTimeMillis());
        orderViewModel.insert(order);
        
        // Save to purchase history
        PurchaseHistoryEntity purchaseHistory = new PurchaseHistoryEntity();
        purchaseHistory.setUsername(username);
        purchaseHistory.setOrderId(order.getOrderId());
        purchaseHistory.setDate(System.currentTimeMillis());
        purchaseHistory.setTotalAmount(totalAmount);
        purchaseHistory.setPaymentMode(paymentMode);
        purchaseHistoryViewModel.insert(purchaseHistory);
        
        // Handle split bill if applicable
        if (splitInfo != null && paymentMode.equals("Split Bill")) {
            try {
                JSONObject splitJson = new JSONObject(splitInfo);
                SplitBillEntity splitBill = new SplitBillEntity();
                splitBill.setOrderId(order.getOrderId());
                splitBill.setTotalAmount(totalAmount);
                splitBill.setMemberCount(splitJson.getInt("numPeople"));
                splitBill.setPerPersonAmount(splitJson.getDouble("share"));
                splitBillViewModel.insert(splitBill);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        cartViewModel.clearCartByUsername(username);
        
        // Show order confirmation
        showOrderConfirmation(order.getOrderId(), totalAmount, paymentMode);
    }

    private void showOrderConfirmation(int orderId, double totalAmount, String paymentMode) {
        String message = "🟢 Your order has been placed successfully!\n" +
                        "Order ID: ORD" + orderId + "\n" +
                        "Placed on: " + new java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(new java.util.Date()) + "\n" +
                        "Total: ₹" + String.format("%.2f", totalAmount) + "\n" +
                        "Payment: " + paymentMode + "\n" +
                        "Thank you for shopping with Grocery Hub! 🛍️";
        
        new AlertDialog.Builder(this)
            .setTitle("🎉 Order Confirmed!")
            .setMessage(message)
            .setPositiveButton("OK", (dialog, which) -> finish())
            .setCancelable(false)
            .show();
    }
}

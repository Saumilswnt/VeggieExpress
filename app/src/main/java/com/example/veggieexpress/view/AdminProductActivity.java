package com.example.veggieexpress.view;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.veggieexpress.R;
import com.example.veggieexpress.model.Product;
import com.example.veggieexpress.viewmodel.ProductViewModel;
import java.util.List;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.widget.EditText;
import com.example.veggieexpress.repository.ProductRepository;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.example.veggieexpress.dao.ProductDao;

public class AdminProductActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private AdminProductAdapter productAdapter;
    private Button btnAddProduct;
    private ProductViewModel productViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_product);

        recyclerView = findViewById(R.id.recyclerViewAdminProducts);
        btnAddProduct = findViewById(R.id.btnAddProduct);
        productAdapter = new AdminProductAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(productAdapter);

        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        productViewModel.getAllProducts().observe(this, products -> {
            productAdapter.setProducts(products);
        });

        btnAddProduct.setOnClickListener(v -> showAddEditProductDialog(null));
        productAdapter.setOnEditListener(product -> showAddEditProductDialog(product));
        productAdapter.setOnDeleteListener(product -> {
            // Remove from Firebase
            DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("products");
            dbRef.child(String.valueOf(product.getProductId())).removeValue();
            // Remove from Room
            ProductRepository.getInstance(this).delete(product);
            Toast.makeText(this, "Product deleted: " + product.getName(), Toast.LENGTH_SHORT).show();
        });
    }

    private void showAddEditProductDialog(Product product) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(product == null ? "Add Product" : "Edit Product");
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_product, null);
        EditText etName = view.findViewById(R.id.etProductName);
        EditText etPrice = view.findViewById(R.id.etProductPrice);
        EditText etCategory = view.findViewById(R.id.etProductCategory);
        EditText etStock = view.findViewById(R.id.etProductStock);
        EditText etImageUrl = view.findViewById(R.id.etProductImageUrl);
        EditText etUnit = view.findViewById(R.id.etProductDescription);
        if (product != null) {
            etName.setText(product.getName());
            etPrice.setText(String.valueOf(product.getPrice()));
            etCategory.setText(product.getCategory());
            etStock.setText(String.valueOf(product.getStock()));
            etImageUrl.setText(product.getImagePath() != null ? product.getImagePath() : "");
            etUnit.setText(product.getUnit() != null ? product.getUnit() : "");
        }
        builder.setView(view);
        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String categoryStr = etCategory.getText().toString().trim();
            String stockStr = etStock.getText().toString().trim();
            String imageUrl = etImageUrl.getText().toString().trim();
            String unit = etUnit.getText().toString().trim();
            if (name.isEmpty() || priceStr.isEmpty() || categoryStr.isEmpty() || stockStr.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
                return;
            }
            double price = Double.parseDouble(priceStr);
            int stock = Integer.parseInt(stockStr);
            Product newProduct = product == null ? new Product() : product;
            newProduct.setName(name);
            newProduct.setPrice(price);
            newProduct.setCategory(categoryStr);
            newProduct.setStock(stock);
            newProduct.setImagePath(imageUrl);
            newProduct.setUnit(unit);
            // Sync with Firebase
            DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("products");
            if (product == null) {
                String key = dbRef.push().getKey();
                newProduct.setProductId(0); // Room will auto-generate, Firebase can use key
                dbRef.child(key).setValue(newProduct);
            } else {
                dbRef.child(String.valueOf(product.getProductId())).setValue(newProduct);
            }
            // Sync with Room
            ProductRepository.getInstance(this).insert(newProduct);
            Toast.makeText(this, "Product saved", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}

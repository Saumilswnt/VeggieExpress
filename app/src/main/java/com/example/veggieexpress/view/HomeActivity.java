package com.example.veggieexpress.view;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.veggieexpress.R;
import com.example.veggieexpress.model.Product;
import com.example.veggieexpress.viewmodel.ProductViewModel;
import com.example.veggieexpress.viewmodel.CartViewModel;
import com.example.veggieexpress.model.CartEntity;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import android.widget.ImageButton;
import android.content.Intent;
import com.example.veggieexpress.utils.DataSeeder;
import com.example.veggieexpress.utils.ThemeManager;

public class HomeActivity extends AppCompatActivity {
    private ProductViewModel productViewModel;
    private RecyclerView recyclerView;
    private ProductAdapter productAdapter;
    private EditText etSearch;
    private Spinner spinnerCategory;
    private List<String> categoryList = new ArrayList<>();
    private List<Product> allProducts = new ArrayList<>();
    private CartViewModel cartViewModel;
    private ImageButton btnCart, btnHistory, btnSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Seed data once
        DataSeeder.seedIfNeeded(this);

        // Apply seasonal theme
        ThemeManager.FestivalTheme currentTheme = ThemeManager.getCurrentTheme(this);
        findViewById(R.id.mainLayout).setBackgroundColor(currentTheme.getBackgroundColor());

        recyclerView = findViewById(R.id.recyclerViewProducts);
        etSearch = findViewById(R.id.etSearch);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnCart = findViewById(R.id.btnCart);
        btnHistory = findViewById(R.id.btnHistory);
        btnSettings = findViewById(R.id.btnSettings);

        productAdapter = new ProductAdapter(new ArrayList<>());
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(productAdapter);

        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);

        productViewModel.getAllProducts().observe(this, products -> {
            if (products == null || products.isEmpty()) {
                // Ensure seeding kicks in if DB is empty
                DataSeeder.seedIfNeeded(this);
            }
            allProducts = products != null ? products : new ArrayList<>();
            productAdapter.setProducts(allProducts);
        });

        productViewModel.getAllCategories().observe(this, categories -> {
            categoryList = categories;
            List<String> categoryNames = new ArrayList<>();
            categoryNames.add("All");
            categoryNames.addAll(categories);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerCategory.setAdapter(adapter);
        });

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                filterProducts();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        productAdapter.setOnAddToCartListener(product -> {
            String username = getSharedPreferences("user_session", MODE_PRIVATE).getString("username", "");
            if (username.isEmpty()) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                return;
            }
            CartEntity cartItem = new CartEntity();
            cartItem.setUsername(username);
            cartItem.setProductId(product.getProductId());
            cartItem.setQuantity(1);
            cartViewModel.insert(cartItem);
            Toast.makeText(this, "✅ Item added! Check your cart.", Toast.LENGTH_SHORT).show();
        });

        btnCart.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, CartActivity.class);
            startActivity(intent);
        });

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ShoppingHistoryActivity.class);
            startActivity(intent);
        });

        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }

    private void filterProducts() {
        String search = etSearch.getText().toString().toLowerCase();
        int catPos = spinnerCategory.getSelectedItemPosition();
        List<Product> filtered = new ArrayList<>();
        
        for (Product p : allProducts) {
            boolean matchesSearch = p.getName().toLowerCase().contains(search);
            boolean matchesCategory = (catPos == 0) || p.getCategory().equals(categoryList.get(catPos - 1));
            
            if (matchesSearch && matchesCategory) {
                filtered.add(p);
            }
        }
        productAdapter.setProducts(filtered);
    }
}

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
import com.example.veggieexpress.viewmodel.CategoryViewModel;
import com.example.veggieexpress.model.Category;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.widget.EditText;
import com.example.veggieexpress.repository.CategoryRepository;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AdminCategoryActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private AdminCategoryAdapter categoryAdapter;
    private Button btnAddCategory;
    private CategoryViewModel categoryViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_category);

        recyclerView = findViewById(R.id.recyclerViewAdminCategories);
        btnAddCategory = findViewById(R.id.btnAddCategory);
        categoryAdapter = new AdminCategoryAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(categoryAdapter);

        categoryViewModel = new ViewModelProvider(this).get(CategoryViewModel.class);
        categoryViewModel.getAllCategories().observe(this, categories -> {
            categoryAdapter.setCategories(categories);
        });

        btnAddCategory.setOnClickListener(v -> showAddEditCategoryDialog(null));
        categoryAdapter.setOnEditListener(category -> showAddEditCategoryDialog(category));
        categoryAdapter.setOnDeleteListener(category -> {
            // Remove from Firebase
            DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("categories");
            dbRef.child(String.valueOf(category.getCategoryId())).removeValue();
            // Remove from Room
            CategoryRepository.getInstance(this).delete(category);
            Toast.makeText(this, "Category deleted: " + category.getName(), Toast.LENGTH_SHORT).show();
        });
    }

    private void showAddEditCategoryDialog(Category category) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(category == null ? "Add Category" : "Edit Category");
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_category, null);
        EditText etName = view.findViewById(R.id.etCategoryName);
        if (category != null) {
            etName.setText(category.getName());
        }
        builder.setView(view);
        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter a category name", Toast.LENGTH_SHORT).show();
                return;
            }
            Category newCategory = category == null ? new Category() : category;
            newCategory.setName(name);
            // Sync with Firebase
            DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("categories");
            if (category == null) {
                String key = dbRef.push().getKey();
                newCategory.setCategoryId(0); // Room will auto-generate, Firebase can use key
                dbRef.child(key).setValue(newCategory);
            } else {
                dbRef.child(String.valueOf(category.getCategoryId())).setValue(newCategory);
            }
            // Sync with Room
            CategoryRepository.getInstance(this).insert(newCategory);
            Toast.makeText(this, "Category saved", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}

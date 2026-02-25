package com.example.veggieexpress.utils;

import android.content.Context;
import android.util.Log;
import com.example.veggieexpress.model.Product;
import com.example.veggieexpress.repository.ProductRepository;
import com.example.veggieexpress.repository.CategoryRepository;
// Firebase imports commented out since Firebase is removed
// import com.google.firebase.database.DataSnapshot;
// import com.google.firebase.database.DatabaseError;
// import com.google.firebase.database.DatabaseReference;
// import com.google.firebase.database.FirebaseDatabase;
// import com.google.firebase.database.ValueEventListener;


public class FirebaseHelper {
    private static final String TAG = "FirebaseHelper";
    // Firebase references commented out since Firebase is removed
    // private final DatabaseReference dbRef;
    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;

    public FirebaseHelper(Context context) {
        // dbRef = FirebaseDatabase.getInstance().getReference();
        productRepo = ProductRepository.getInstance(context);
        categoryRepo = CategoryRepository.getInstance(context);
    }

    public void syncProducts() {
        // Firebase sync commented out since Firebase is removed
        Log.d(TAG, "Firebase sync disabled - using local data only");
        /*
        dbRef.child("products").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Product> products = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Product p = ds.getValue(Product.class);
                    if (p != null) products.add(p);
                }
                for (Product p : products) productRepo.insert(p);
                Log.d(TAG, "Products synced: " + products.size());
            }
            @Override
            public void onCancelled(DatabaseError error) {
                Log.e(TAG, "Failed to fetch products", error.toException());
            }
        });
        */
    }

    public void syncCategories() {
        // Firebase sync commented out since Firebase is removed
        Log.d(TAG, "Firebase sync disabled - using local data only");
        /*
        dbRef.child("categories").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Category> categories = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Category c = ds.getValue(Category.class);
                    if (c != null) categories.add(c);
                }
                for (Category c : categories) categoryRepo.insert(c);
                Log.d(TAG, "Categories synced: " + categories.size());
            }
            @Override
            public void onCancelled(DatabaseError error) {
                Log.e(TAG, "Failed to fetch categories", error.toException());
            }
        });
        */
    }
}

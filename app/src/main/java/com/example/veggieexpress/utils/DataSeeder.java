package com.example.veggieexpress.utils;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.room.Room;
import com.example.veggieexpress.AppDatabase;
import com.example.veggieexpress.dao.ProductDao;
import com.example.veggieexpress.model.Product;
import java.util.Arrays;

public class DataSeeder {
    private static final String SEED_PREF = "seed_prefs";
    private static final String KEY_SEEDED = "seeded_v3";

    public static void seedIfNeeded(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(SEED_PREF, Context.MODE_PRIVATE);
        new Thread(() -> {
            AppDatabase db = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "veggieexpress_db").build();
            ProductDao productDao = db.productDao();
            boolean alreadySeededPref = prefs.getBoolean(KEY_SEEDED, false);
            try {
                // If DB is empty, seed regardless of pref; this fixes cases after migrations or clears
                if (!alreadySeededPref || productDao.countProducts() == 0) {
                    // Clear existing data so new image-matching names take effect
                    try { db.clearAllTables(); } catch (Exception ignored) {}

            // GRAINS & CEREALS
            insertProduct(productDao, makeProduct("wheatflour", "Grains & Cereals", 40, "kg"));
            insertProduct(productDao, makeProduct("ricesonamasoori", "Grains & Cereals", 60, "kg"));
            insertProduct(productDao, makeProduct("riceraw", "Grains & Cereals", 40, "kg"));
            insertProduct(productDao, makeProduct("ricebrown", "Grains & Cereals", 80, "kg"));
            insertProduct(productDao, makeProduct("riceboiled", "Grains & Cereals", 40, "kg"));
            insertProduct(productDao, makeProduct("ricebasmati", "Grains & Cereals", 95, "kg"));
            insertProduct(productDao, makeProduct("oats", "Grains & Cereals", 120, "kg"));
            insertProduct(productDao, makeProduct("maida", "Grains & Cereals", 42, "kg"));
            insertProduct(productDao, makeProduct("besan", "Grains & Cereals", 82, "kg"));
            insertProduct(productDao, makeProduct("breadloaf", "Grains & Cereals", 55, "loaf"));

            // VEGETABLES
            insertProduct(productDao, makeProduct("potato", "Vegetables", 35, "kg"));
            insertProduct(productDao, makeProduct("onionbig", "Vegetables", 30, "kg"));
            insertProduct(productDao, makeProduct("onionsmall", "Vegetables", 60, "kg"));
            insertProduct(productDao, makeProduct("tomato", "Vegetables", 40, "kg"));
            insertProduct(productDao, makeProduct("carrot", "Vegetables", 50, "kg"));
            insertProduct(productDao, makeProduct("capsicum", "Vegetables", 60, "kg"));
            insertProduct(productDao, makeProduct("spinach", "Vegetables", 12, "kg"));
            insertProduct(productDao, makeProduct("cabbage", "Vegetables", 35, "kg"));
            insertProduct(productDao, makeProduct("cauliflower", "Vegetables", 20, "piece"));
            insertProduct(productDao, makeProduct("brinjal", "Vegetables", 28, "kg"));
            insertProduct(productDao, makeProduct("bottlegourd", "Vegetables", 25, "kg"));
            insertProduct(productDao, makeProduct("ridgegourd", "Vegetables", 20, "kg"));
            insertProduct(productDao, makeProduct("okra", "Vegetables", 30, "kg"));
            insertProduct(productDao, makeProduct("pumpkin", "Vegetables", 16, "kg"));
            insertProduct(productDao, makeProduct("bittergourd", "Vegetables", 44, "kg"));
            insertProduct(productDao, makeProduct("frenchbeans", "Vegetables", 70, "kg"));
            insertProduct(productDao, makeProduct("garlic", "Vegetables", 110, "kg"));
            insertProduct(productDao, makeProduct("ginger", "Vegetables", 160, "kg"));

            // FRUITS
            insertProduct(productDao, makeProduct("banana", "Fruits", 65, "dozen"));
            insertProduct(productDao, makeProduct("apple", "Fruits", 180, "kg"));
            insertProduct(productDao, makeProduct("orange", "Fruits", 80, "kg"));
            insertProduct(productDao, makeProduct("grapes", "Fruits", 90, "kg"));
            insertProduct(productDao, makeProduct("watermelon", "Fruits", 30, "kg"));
            insertProduct(productDao, makeProduct("papaya", "Fruits", 35, "kg"));
            insertProduct(productDao, makeProduct("pomegranate", "Fruits", 160, "kg"));
            insertProduct(productDao, makeProduct("mangoseasonal", "Fruits", 120, "kg"));

            // DAIRY & EGGS
            insertProduct(productDao, makeProduct("milk", "Dairy & Eggs", 60, "litre"));
            insertProduct(productDao, makeProduct("curd", "Dairy & Eggs", 70, "kg"));
            insertProduct(productDao, makeProduct("paneer", "Dairy & Eggs", 320, "kg"));
            insertProduct(productDao, makeProduct("butter", "Dairy & Eggs", 570, "kg"));
            insertProduct(productDao, makeProduct("ghee", "Dairy & Eggs", 425, "250ml"));
            insertProduct(productDao, makeProduct("cheese", "Dairy & Eggs", 350, "kg"));
            insertProduct(productDao, makeProduct("eggs", "Dairy & Eggs", 65, "dozen"));

            // SPICES, CONDIMENTS & OIL
            insertProduct(productDao, makeProduct("turmericpowder", "Spices & Condiments", 200, "kg"));
            insertProduct(productDao, makeProduct("redchilipowder", "Spices & Condiments", 300, "kg"));
            insertProduct(productDao, makeProduct("corianderpowder", "Spices & Condiments", 150, "kg"));
            insertProduct(productDao, makeProduct("garammasala", "Spices & Condiments", 81, "100g"));
            insertProduct(productDao, makeProduct("mustardoil", "Spices & Condiments", 120, "litre"));
            insertProduct(productDao, makeProduct("sunfloweroil", "Spices & Condiments", 140, "litre"));
            insertProduct(productDao, makeProduct("salt", "Spices & Condiments", 20, "kg"));
            insertProduct(productDao, makeProduct("rajmared", "Pulses & Lentils", 95, "kg"));
            insertProduct(productDao, makeProduct("moongdal", "Pulses & Lentils", 100, "kg"));
            insertProduct(productDao, makeProduct("masoordal", "Pulses & Lentils", 100, "kg"));
            insertProduct(productDao, makeProduct("chanadal", "Pulses & Lentils", 100, "kg"));
            insertProduct(productDao, makeProduct("kabulichana", "Pulses & Lentils", 110, "kg"));

            // SNACKS & BEVERAGES
            insertProduct(productDao, makeProduct("laysclassicalsalted", "Snacks & Beverages", 35, "100g"));
            insertProduct(productDao, makeProduct("parleg", "Snacks & Beverages", 80, "800g"));
            insertProduct(productDao, makeProduct("oreochocolatesandwiich", "Snacks & Beverages", 40, "120g"));
            insertProduct(productDao, makeProduct("dairymilksilkchocolate", "Snacks & Beverages", 170, "150g"));
            insertProduct(productDao, makeProduct("topicanaorangejuice", "Snacks & Beverages", 110, "1L"));
            insertProduct(productDao, makeProduct("cocacola", "Snacks & Beverages", 95, "2L"));

            // HOUSEHOLD & CLEANING
            insertProduct(productDao, makeProduct("surfexcelmaticdetergent", "Household & Cleaning", 420, "2kg"));
            insertProduct(productDao, makeProduct("arielcompletedetergent", "Household & Cleaning", 210, "1L"));
            insertProduct(productDao, makeProduct("vimdishwashgel", "Household & Cleaning", 110, "500ml"));
            insertProduct(productDao, makeProduct("harpictoiletcleaner", "Household & Cleaning", 155, "1L"));

                    prefs.edit().putBoolean(KEY_SEEDED, true).apply();
                }
            } catch (Exception ignored) {
            }
        }).start();
    }

    private static Product makeProduct(String name, String category, double price, String unit) {
        Product p = new Product();
        p.setName(name);
        p.setCategory(category);
        p.setPrice(price);
        p.setUnit(unit);
        p.setImagePath(""); // Empty for now
        p.setStock(100);
        return p;
    }

    private static void insertProduct(ProductDao dao, Product product) {
        try {
            dao.insert(product);
        } catch (Exception ignored) {}
    }
}
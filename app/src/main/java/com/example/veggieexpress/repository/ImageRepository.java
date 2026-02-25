package com.example.veggieexpress.repository;

import android.content.Context;
import android.content.res.AssetManager;

import com.example.veggieexpress.model.Product;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ImageRepository {
    private static ImageRepository instance;
    private final Map<Integer, String> productIdToUrl = new HashMap<>();
    private final Map<String, String> productNameToUrl = new HashMap<>();
    private boolean initialized = false;

    private ImageRepository() { }

    public static synchronized ImageRepository getInstance() {
        if (instance == null) {
            instance = new ImageRepository();
        }
        return instance;
    }

    public synchronized void ensureInitialized(Context context) {
        if (initialized) return;
        try {
            AssetManager am = context.getApplicationContext().getAssets();
            try (InputStream is = am.open("product_images.csv");
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) continue;
                    if (isHeader) { isHeader = false; continue; }
                    String[] parts = line.split(",");
                    if (parts.length < 3) continue;
                    try {
                        int productId = Integer.parseInt(parts[0].trim());
                        String name = parts[1].trim();
                        String url = parts[2].trim();
                        if (!url.isEmpty()) {
                            productIdToUrl.put(productId, url);
                            if (!name.isEmpty()) {
                                productNameToUrl.put(name.toLowerCase(), url);
                            }
                        }
                    } catch (NumberFormatException ignored) { }
                }
            }
            initialized = true;
        } catch (Exception e) {
            // If CSV missing, keep maps empty; callers will fallback to placeholders
            initialized = true;
        }
    }

    public String getImageUrl(Context context, Product product) {
        if (product == null) return null;
        String imagePath = product.getImagePath();
        if (imagePath != null && (imagePath.startsWith("http://") || imagePath.startsWith("https://"))) {
            return imagePath;
        }
        ensureInitialized(context);
        String byId = productIdToUrl.get(product.getProductId());
        if (byId != null && !byId.isEmpty()) return byId;
        String byName = productNameToUrl.get(safeLower(product.getName()));
        if (byName != null && !byName.isEmpty()) return byName;
        return null;
    }

    private String safeLower(String s) {
        return s == null ? null : s.toLowerCase();
    }
}



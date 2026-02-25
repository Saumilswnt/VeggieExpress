package com.example.veggieexpress.utils;

import android.content.Context;
import android.content.res.Resources;
import android.text.TextUtils;
import android.util.Log;
import com.example.veggieexpress.R;

public class ImageUtils {
    /**
     * Gets the drawable resource ID that matches the given name, if available.
     * Tries .png, .webp, and .jpg in that order as Android internally treats these as drawables.
     * @param context Context
     * @param name    Product or image name
     * @return drawable resource id or 0 if not found
     */
    public static int getDrawableResId(Context context, String name) {
        if (context == null || TextUtils.isEmpty(name)) return 0;
        String drawableName = name
                .trim().toLowerCase()
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("_+", "_")
                .replaceAll("^_|_$", "");
        Resources res = context.getResources();
        int resId = res.getIdentifier(drawableName, "drawable", context.getPackageName());
        Log.d("DRAWABLE_LOOKUP", "Trying: '"+drawableName+"'. Result: " + resId);
        if (resId != 0) return resId;
        // Try with ids with suffix _png/_webp/_jpg if dual files
        int pngResId = res.getIdentifier(drawableName + "_png", "drawable", context.getPackageName());
        if (pngResId != 0) {
            Log.d("DRAWABLE_LOOKUP", "Found PNG as: '"+drawableName+"_png'");
            return pngResId;
        }
        int webpResId = res.getIdentifier(drawableName + "_webp", "drawable", context.getPackageName());
        if (webpResId != 0) {
            Log.d("DRAWABLE_LOOKUP", "Found WEBP as: '"+drawableName+"_webp'");
            return webpResId;
        }
        int jpgResId = res.getIdentifier(drawableName + "_jpg", "drawable", context.getPackageName());
        if (jpgResId != 0) {
            Log.d("DRAWABLE_LOOKUP", "Found JPG as: '"+drawableName+"_jpg'");
            return jpgResId;
        }
        return 0;
    }
}

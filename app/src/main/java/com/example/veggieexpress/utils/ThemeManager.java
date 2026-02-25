package com.example.veggieexpress.utils;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Calendar;

public class ThemeManager {
    private static final String THEME_PREFS = "theme_prefs";
    private static final String KEY_CURRENT_THEME = "current_theme";
    
    public enum FestivalTheme {
        DIWALI("Diwali", 0xFFD97706, 0xFF059669, 0xFFFEF3C7, 0xFFD1FAE5),
        CHRISTMAS("Christmas", 0xFFDC2626, 0xFFF8FAFC, 0xFFFEE2E2, 0xFFF1F5F9),
        HOLI("Holi", 0xFFEC4899, 0xFF10B981, 0xFFFCE7F3, 0xFFD1FAE5),
        EID("Eid", 0xFF7C3AED, 0xFFF59E0B, 0xFFEDE9FE, 0xFFFEF3C7),
        DEFAULT("Default", 0xFF388E3C, 0xFFF6FFF2, 0xFFA5D6A7, 0xFFC8E6C9);
        
        private final String name;
        private final int primaryColor;
        private final int backgroundColor;
        private final int accentColor;
        private final int lightAccentColor;
        
        FestivalTheme(String name, int primaryColor, int backgroundColor, int accentColor, int lightAccentColor) {
            this.name = name;
            this.primaryColor = primaryColor;
            this.backgroundColor = backgroundColor;
            this.accentColor = accentColor;
            this.lightAccentColor = lightAccentColor;
        }
        
        public String getName() { return name; }
        public int getPrimaryColor() { return primaryColor; }
        public int getBackgroundColor() { return backgroundColor; }
        public int getAccentColor() { return accentColor; }
        public int getLightAccentColor() { return lightAccentColor; }
    }
    
    public static FestivalTheme getCurrentTheme(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(THEME_PREFS, Context.MODE_PRIVATE);
        String themeName = prefs.getString(KEY_CURRENT_THEME, "DEFAULT");
        
        try {
            return FestivalTheme.valueOf(themeName);
        } catch (IllegalArgumentException e) {
            return FestivalTheme.DEFAULT;
        }
    }
    
    public static void setTheme(Context context, FestivalTheme theme) {
        SharedPreferences prefs = context.getSharedPreferences(THEME_PREFS, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_CURRENT_THEME, theme.name()).apply();
    }
    
    public static FestivalTheme getSeasonalTheme() {
        Calendar calendar = Calendar.getInstance();
        int month = calendar.get(Calendar.MONTH);
        
        // Diwali (October-November)
        if (month == Calendar.OCTOBER || month == Calendar.NOVEMBER) {
            return FestivalTheme.DIWALI;
        }
        // Christmas (December)
        else if (month == Calendar.DECEMBER) {
            return FestivalTheme.CHRISTMAS;
        }
        // Holi (March)
        else if (month == Calendar.MARCH) {
            return FestivalTheme.HOLI;
        }
        // Eid (April-May)
        else if (month == Calendar.APRIL || month == Calendar.MAY) {
            return FestivalTheme.EID;
        }
        // Default theme
        else {
            return FestivalTheme.DEFAULT;
        }
    }
    
    public static void applySeasonalTheme(Context context) {
        FestivalTheme seasonalTheme = getSeasonalTheme();
        setTheme(context, seasonalTheme);
    }
}

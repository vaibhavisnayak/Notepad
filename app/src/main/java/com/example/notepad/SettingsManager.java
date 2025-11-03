package com.example.notepad;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

public class SettingsManager {

    private static final String PREFS_NAME = "AppUserSettings";
    private static final String KEY_THEME_MODE = "ThemeMode";
    private static final String KEY_THEME_COLOR = "ThemeColor";
    private static final String KEY_FONT_SIZE = "FontSize";

    // Default values
    private static final String DEFAULT_MODE = "light";
    private static final String DEFAULT_COLOR = "purple";
    private static final String DEFAULT_FONT = "medium";

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    public SettingsManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Saves settings to both SharedPreferences (for speed) and DBHelper (for backup).
     */
    public void saveSettings(DBHelper dbHelper, String userId, String mode, String color, String fontSize) {
        // Save to SharedPreferences
        editor.putString(KEY_THEME_MODE, mode);
        editor.putString(KEY_THEME_COLOR, color);
        editor.putString(KEY_FONT_SIZE, fontSize);
        editor.apply();

        // Save to Database
        if (dbHelper != null && userId != null) {
            dbHelper.saveSettings(userId, mode, color, fontSize);
        }
    }

    /**
     * Loads settings from SharedPreferences.
     */
    public Settings loadSettings() {
        String mode = prefs.getString(KEY_THEME_MODE, DEFAULT_MODE);
        String color = prefs.getString(KEY_THEME_COLOR, DEFAULT_COLOR);
        String font = prefs.getString(KEY_FONT_SIZE, DEFAULT_FONT);
        return new Settings(mode, color, font);
    }

    /**
     * This method must be called in BaseActivity's onCreate,
     * BEFORE super.onCreate() and setContentView().
     */
    public static void applyTheme(Activity activity) {
        SettingsManager manager = new SettingsManager(activity);
        Settings settings = manager.loadSettings();

        String mode = settings.getThemeMode();
        String color = settings.getThemeColor();

        // Logic to select the correct theme from themes.xml
        if (mode.equals("light")) {
            if (color.equals("purple")) {
                activity.setTheme(R.style.AppTheme_Light_Purple);
            } else if (color.equals("blue")) {
                activity.setTheme(R.style.AppTheme_Light_Blue);
            } else if (color.equals("green")) {
                activity.setTheme(R.style.AppTheme_Light_Green);
            } else if (color.equals("red")) {
                activity.setTheme(R.style.AppTheme_Light_Red);
            }
        } else if (mode.equals("dark")) {
            if (color.equals("purple")) {
                activity.setTheme(R.style.AppTheme_Dark_Purple);
            } else if (color.equals("blue")) {
                activity.setTheme(R.style.AppTheme_Dark_Blue);
            } else if (color.equals("green")) {
                activity.setTheme(R.style.AppTheme_Dark_Green);
            } else if (color.equals("red")) {
                activity.setTheme(R.style.AppTheme_Dark_Red);
            }
        }
    }

    /**
     * This method must be called in BaseActivity's attachBaseContext().
     */
    public static Context applyFontSize(Context context) {
        SettingsManager manager = new SettingsManager(context);
        Settings settings = manager.loadSettings();
        String fontSize = settings.getFontSize();

        float scale;
        if (fontSize.equals("small")) {
            scale = 0.85f;
        } else if (fontSize.equals("large")) {
            scale = 1.15f;
        } else {
            scale = 1.0f; // medium
        }

        Configuration configuration = context.getResources().getConfiguration();
        configuration.fontScale = scale;
        return context.createConfigurationContext(configuration);
    }
}
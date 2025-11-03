package com.example.notepad;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.util.Log; // <-- Add Log import
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton; // <-- Add AppCompatButton import

public class ThemeHelper {

    private static final String PREFS_NAME = "Notepad2Prefs";
    private static final float FONT_SIZE_MEDIUM = 16f;
    // Using one of your custom colors as default, change if needed
    private static final int DEFAULT_BUTTON_COLOR = Color.parseColor("#07B7DC");

    // Helper method: Retrieves the saved custom button color
    public static int getButtonColor(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt("button_color", DEFAULT_BUTTON_COLOR);
    }

    // Helper method: Retrieves text color based on mode
    public static int getTextColor(AppCompatActivity activity) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String themeMode = prefs.getString("ThemeMode", "Light");
        boolean isDarkMode = themeMode.equals("Dark");
        return isDarkMode ? Color.WHITE : Color.BLACK;
    }

    // Helper method: Retrieves font size
    public static float getFontSize(AppCompatActivity activity) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getFloat("font_size", FONT_SIZE_MEDIUM);
    }

    public static void applyTheme(AppCompatActivity activity) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // Load Preferences
        String themeMode = prefs.getString("ThemeMode", "Light");
        boolean isDarkMode = themeMode.equals("Dark");
        int buttonColor = prefs.getInt("button_color", DEFAULT_BUTTON_COLOR);
        int buttonTextColor = prefs.getInt("button_text_color", Color.WHITE); // Defaulting to white, adjust if needed
        int textColor = isDarkMode ? Color.WHITE : Color.BLACK;
        float fontSize = prefs.getFloat("font_size", FONT_SIZE_MEDIUM);
        int backgroundColor = isDarkMode ? Color.BLACK : Color.WHITE;

        // Log the loaded colors for debugging
        Log.d("ThemeHelper", "Applying Theme - Mode: " + themeMode +
                ", ButtonColor: " + String.format("#%06X", (0xFFFFFF & buttonColor)) +
                ", TextColor: " + String.format("#%06X", (0xFFFFFF & textColor)));


        // Apply Main Background Color
        View rootView = activity.findViewById(android.R.id.content);
        if (rootView == null) {
            rootView = activity.getWindow().getDecorView().getRootView();
        }
        if (rootView != null) {
            rootView.setBackgroundColor(backgroundColor);
        }

        // Apply Recursive Styling to ALL views
        applyRecursiveStyling(activity.getWindow().getDecorView().getRootView(), textColor, fontSize, buttonColor, buttonTextColor);
    }

    // --- UPDATED Recursive Method ---
    private static void applyRecursiveStyling(View view, int textColor, float fontSize, int buttonColor, int buttonTextColor) {

        if (view instanceof TextView) { // Includes Button, EditText, CheckBox etc.
            TextView tv = (TextView) view;
            tv.setTextColor(textColor);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSize);

            // Special handling JUST for Buttons to set background tint and text color
            if (view instanceof AppCompatButton || view instanceof Button) {
                Log.d("ThemeHelper", "Found Button/AppCompatButton: " + view.getClass().getSimpleName() + " ID: " + view.getId()); // Log found buttons
                try {
                    ColorStateList tintList = ColorStateList.valueOf(buttonColor);
                    // Use ViewCompat for broader compatibility if needed, but this usually works
                    view.setBackgroundTintList(tintList);
                    ((TextView) view).setTextColor(buttonTextColor); // Set button text color
                    Log.d("ThemeHelper", "Applied tint: " + String.format("#%06X", (0xFFFFFF & buttonColor)) + " TextColor: " + String.format("#%06X", (0xFFFFFF & buttonTextColor)));
                } catch (Exception e) {
                    Log.e("ThemeHelper", "Error applying tint to button: " + e.getMessage());
                }
            }

        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyRecursiveStyling(group.getChildAt(i), textColor, fontSize, buttonColor, buttonTextColor);
            }
        }
        // No special background handling for layouts needed here, let XML or default theme handle it
    }

    // (These methods are kept but might not be strictly necessary if applyTheme covers all cases)
    public static void applyTextAndFontSize(View view, int textColor, float fontSize) {
        applyRecursiveStyling(view, textColor, fontSize, getButtonColor(view.getContext()), Color.WHITE); // Use context to get default color
    }
}
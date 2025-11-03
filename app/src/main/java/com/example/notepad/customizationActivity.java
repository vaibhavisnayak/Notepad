package com.example.notepad;

import android.content.SharedPreferences;
import android.content.res.ColorStateList; // Import ColorStateList
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue; // Keep TypedValue for the local applyFontSize (if you uncomment it later)
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast; // Import Toast

import androidx.appcompat.app.AppCompatActivity; // Extend AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.drawable.DrawableCompat;

// Extend AppCompatActivity directly
public class customizationActivity extends AppCompatActivity {

    // Color constants
    private static final int COLOR_1 = Color.parseColor("#FF8975"); // Light Red
    private static final int COLOR_2 = Color.parseColor("#59EBCB"); // Aqua Blue
    private static final int COLOR_3 = Color.parseColor("#34495E"); // Dark Blue/Cement
    private static final int COLOR_4 = Color.parseColor("#07B7DC"); // Blue

    // Font size constants (Floats for saving)
    private static final float FONT_SIZE_SMALL_F = 12f;
    private static final float FONT_SIZE_MEDIUM_F = 16f;
    private static final float FONT_SIZE_LARGE_F = 20f;

    // UI variables
    private RelativeLayout rootLayout;
    private RadioGroup rgMode, rgFontSize;
    private RadioButton rbLight, rbDark, rbSmall, rbMedium, rbLarge;
    private TextView tvTitle, tvCustomization, tvMode, tvThemeColor, tvFontSize;
    private Button btnApply; // Ensure this matches the type in XML (Button or AppCompatButton)
    private View circleColor1, circleColor2, circleColor3, circleColor4;

    // State variables
    private SharedPreferences prefs;
    private String selectedThemeMode = "Light";
    private int selectedButtonColor = COLOR_4; // Default color
    private int selectedButtonTextColor = Color.WHITE;
    private float selectedFontSizeFloat = FONT_SIZE_MEDIUM_F; // Store float for saving

    private boolean isLoading = false; // Flag to prevent listener loops

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // --- Theme mode setup ---
        prefs = getSharedPreferences("Notepad2Prefs", MODE_PRIVATE);
        String themeMode = prefs.getString("ThemeMode", "Light");
        switch (themeMode) {
            case "Light": AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO); break;
            case "Dark": AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES); break;
            default: AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM); break;
        }
        // --- End Theme mode setup ---

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customization);

        // --- Toolbar Setup ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // --- Initialize Views ---
        rootLayout = findViewById(R.id.root_layout);
        rgMode = findViewById(R.id.rg_mode);
        rgFontSize = findViewById(R.id.rg_font_size);
        rbLight = findViewById(R.id.rb_light);
        rbDark = findViewById(R.id.rb_dark);
        rbSmall = findViewById(R.id.rb_small);
        rbMedium = findViewById(R.id.rb_medium);
        rbLarge = findViewById(R.id.rb_large);
        tvTitle = findViewById(R.id.tv_title);
        tvCustomization = findViewById(R.id.tv_customization);
        tvMode = findViewById(R.id.tv_mode);
        tvThemeColor = findViewById(R.id.tv_theme_color);
        tvFontSize = findViewById(R.id.tv_font_size);
        btnApply = findViewById(R.id.btn_apply); // Use Button or cast if needed
        circleColor1 = findViewById(R.id.circle_color_blue); // Maps to COLOR_4
        circleColor2 = findViewById(R.id.circle_color_green); // Maps to COLOR_2
        circleColor3 = findViewById(R.id.circle_color_red);   // Maps to COLOR_1
        circleColor4 = findViewById(R.id.circle_color_purple); // Maps to COLOR_3

        // --- Set Circle Background Colors ---
        setCircleBackground(circleColor1, COLOR_4);
        setCircleBackground(circleColor2, COLOR_2);
        setCircleBackground(circleColor3, COLOR_1);
        setCircleBackground(circleColor4, COLOR_3);

        // --- Load initial preferences ---
        loadPreferences();

        // --- Listeners ---
        rgMode.setOnCheckedChangeListener((group, checkedId) -> {
            if (isLoading) return;
            SharedPreferences.Editor editor = prefs.edit();
            if (checkedId == R.id.rb_light) {
                selectedThemeMode = "Light";
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                editor.putString("ThemeMode", "Light");
                // Optional: Update text colors immediately if not using recreate()
                // setTextColors(Color.BLACK);
            } else if (checkedId == R.id.rb_dark) {
                selectedThemeMode = "Dark";
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                editor.putString("ThemeMode", "Dark");
                // Optional: Update text colors immediately if not using recreate()
                // setTextColors(Color.WHITE);
            }
            editor.apply();
            recreate(); // Recreate to apply background/text color changes fully
        });

        // Theme color selections - These call setButtonTheme below
        circleColor1.setOnClickListener(v -> setButtonTheme(COLOR_4, Color.WHITE));
        circleColor2.setOnClickListener(v -> setButtonTheme(COLOR_2, Color.BLACK));
        circleColor3.setOnClickListener(v -> setButtonTheme(COLOR_1, Color.WHITE));
        circleColor4.setOnClickListener(v -> setButtonTheme(COLOR_3, Color.WHITE));

        // Font Size listener
        rgFontSize.setOnCheckedChangeListener((group, checkedId) -> {
            if (isLoading) return;
            if (checkedId == R.id.rb_small) {
                selectedFontSizeFloat = FONT_SIZE_SMALL_F;
            } else if (checkedId == R.id.rb_medium) {
                selectedFontSizeFloat = FONT_SIZE_MEDIUM_F;
            } else if (checkedId == R.id.rb_large) {
                selectedFontSizeFloat = FONT_SIZE_LARGE_F;
            }
            // Apply font size locally *only* to elements on this page
            applyLocalFontSize(selectedFontSizeFloat);
        });

        // Apply Button Listener
        btnApply.setOnClickListener(v -> savePreferencesAndFinish());
    }

    // Handle Toolbar back arrow
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    // Sets the 'Apply' button's theme locally and updates state
    private void setButtonTheme(int color, int textColor) {
        Log.d("Customization", "setButtonTheme called with Color: " + String.format("#%06X", (0xFFFFFF & color)));
        selectedButtonColor = color;
        selectedButtonTextColor = textColor;
        if (btnApply != null) {
            try {
                // *** Use setBackgroundTintList for proper tinting ***
                ColorStateList tintList = ColorStateList.valueOf(selectedButtonColor);
                btnApply.setBackgroundTintList(tintList);
                btnApply.setTextColor(selectedButtonTextColor);
                Log.d("Customization", "Applied tint to btnApply.");
            } catch (Exception e) {
                Log.e("Customization", "Error setting apply button theme: " + e.getMessage());
            }
        } else {
            Log.w("Customization", "btnApply is null in setButtonTheme.");
        }
    }

    // Applies font size LOCALLY to specific TextViews on this page
    private void applyLocalFontSize(float baseSize) {
        try {
            tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseSize + 4); // Adjusted mapping
            tvCustomization.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseSize + 2);
            tvMode.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseSize);
            tvThemeColor.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseSize);
            tvFontSize.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseSize);
            rbLight.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseSize);
            rbDark.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseSize);
            rbSmall.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseSize);
            rbMedium.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseSize);
            rbLarge.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseSize);
            // btnApply text size will be handled by ThemeHelper if used, or add manually:
            btnApply.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseSize);
        } catch(Exception e) {
            Log.e("Customization", "Error applying local font size: " + e.getMessage());
        }
    }


    // Helper to set background tint on circle Views
    private void setCircleBackground(View view, int color) {
        if (view != null && view.getBackground() != null) {
            try {
                Drawable wrappedDrawable = DrawableCompat.wrap(view.getBackground().mutate());
                DrawableCompat.setTint(wrappedDrawable, color);
                view.setBackground(wrappedDrawable);
            } catch (Exception e) {
                Log.e("Customization", "Error setting circle background: " + e.getMessage());
            }
        }
    }

    // Saves all selected preferences
    private void savePreferencesAndFinish() {
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("ThemeMode", selectedThemeMode);
        editor.putInt("button_color", selectedButtonColor);
        editor.putInt("button_text_color", selectedButtonTextColor);
        editor.putFloat("font_size", selectedFontSizeFloat); // Save float
        editor.apply();

        Toast.makeText(this, "Settings Saved!", Toast.LENGTH_SHORT).show();

        // Optionally trigger a recreate() if you want the font change applied *before* leaving
        // recreate(); // Uncomment if needed, but BaseActivity handles font on next load

        finish(); // Go back to the previous activity
    }

    // Loads preferences and sets the initial state of UI elements
    private void loadPreferences() {
        isLoading = true; // Prevent listeners

        // Load saved values
        selectedButtonColor = prefs.getInt("button_color", COLOR_4);
        selectedButtonTextColor = prefs.getInt("button_text_color", Color.WHITE);
        selectedFontSizeFloat = prefs.getFloat("font_size", FONT_SIZE_MEDIUM_F); // Load float
        selectedThemeMode = prefs.getString("ThemeMode", "Light");

        // Apply Mode RadioButton state
        if (selectedThemeMode.equals("Dark")) {
            rbDark.setChecked(true);
            // setTextColors(Color.WHITE); // Optional: Set local text color immediately
        } else {
            rbLight.setChecked(true);
            // setTextColors(Color.BLACK); // Optional: Set local text color immediately
        }

        // Apply Button Color state locally to Apply button
        setButtonTheme(selectedButtonColor, selectedButtonTextColor);

        // Apply Font Size RadioButton state based on loaded float
        if (selectedFontSizeFloat == FONT_SIZE_SMALL_F) {
            rbSmall.setChecked(true);
        } else if (selectedFontSizeFloat == FONT_SIZE_LARGE_F) {
            rbLarge.setChecked(true);
        } else {
            rbMedium.setChecked(true);
        }
        // Apply font size locally on load
        applyLocalFontSize(selectedFontSizeFloat);

        isLoading = false; // Enable listeners
    }

    // Optional: Keep setTextColors if you want immediate text changes on mode toggle
    private void setTextColors(int color) {
        try {
            tvTitle.setTextColor(color);
            tvCustomization.setTextColor(color);
            tvMode.setTextColor(color);
            tvThemeColor.setTextColor(color);
            tvFontSize.setTextColor(color);
            rbLight.setTextColor(color);
            rbDark.setTextColor(color);
            rbSmall.setTextColor(color);
            rbMedium.setTextColor(color);
            rbLarge.setTextColor(color);
        } catch(Exception e) {
            Log.e("Customization", "Error setting text colors: " + e.getMessage());
        }
    }

}
package com.example.notepad;

import android.content.Intent;
import android.content.SharedPreferences; // <-- IMPORT ADDED
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate; // <-- IMPORT ADDED
import com.example.notepad.databinding.ActivityEnterPinBinding;
import java.util.ArrayList;
import java.util.List;
import android.content.res.ColorStateList;
import android.util.TypedValue;
import androidx.core.content.ContextCompat;

// Make sure ThemeHelper is imported if not in the same package
import com.example.notepad.ThemeHelper;

public class EnterPinActivity extends AppCompatActivity {
    private ActivityEnterPinBinding binding;
    private final StringBuilder pin = new StringBuilder();
    private List<ImageView> dots;
    private DBHelper dbHelper;
    private String savedPin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // --- ADDED THEME LOGIC START ---
        SharedPreferences sharedPreferences = getSharedPreferences("Notepad2Prefs", MODE_PRIVATE);
        // Get saved theme mode, default to "Light" if nothing is saved
        String themeMode = sharedPreferences.getString("ThemeMode", "Light");

        // Apply the theme mode (Light/Dark)
        switch (themeMode) {
            case "Light":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case "Dark":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            default: // "System" or any other value
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
        // --- ADDED THEME LOGIC END ---

        super.onCreate(savedInstanceState); // This MUST come after setting the theme

        dbHelper = new DBHelper(this);
        // Assuming CURRENT_USER_ID is correctly defined elsewhere (e.g., static in NotepadActivity)
        savedPin = dbHelper.getPin(NotepadActivity.CURRENT_USER_ID);

        // Check if setup is needed (redirect if PIN not set)
        if (savedPin == null) {
            // Redirect to the setup flow (e.g., SecurityQuestionActivity)
            // Ensure this logic matches your app's onboarding flow
            Intent setupIntent = new Intent(this, SecurityQuestionActivity.class);
            setupIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clear back stack
            startActivity(setupIntent);
            finish(); // Prevent returning to this screen without setup
            return; // Stop further execution of onCreate
        }

        binding = ActivityEnterPinBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initializeDots();
        setNumericButtonListeners();
        setBackspaceListener();

        binding.tvForgotPin.setOnClickListener(v ->
                startActivity(new Intent(this, SecurityQuestionAnswerActivity.class)));

        // Check PIN immediately when 4 digits are entered or via the button
        binding.btnEnterPin.setOnClickListener(v -> checkPin());
    }

    // --- ADDED onResume METHOD ---
    @Override
    protected void onResume() {
        super.onResume();
        // Apply the custom theme colors and font size from ThemeHelper
        ThemeHelper.applyTheme(this);
        // Re-update dots in case theme changed dot colors
        updateDots();
    }
    // --- END of onResume ---

    private void checkPin() {
        if (pin.toString().equals(savedPin)) {
            // PIN correct, navigate to the main activity
            Intent mainIntent = new Intent(this, NotepadActivity.class);
            mainIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(mainIntent);
            finish(); // Close the PIN screen
        } else {
            // PIN incorrect
            Toast.makeText(this, R.string.invalid_pin, Toast.LENGTH_SHORT).show();
            pin.setLength(0); // Clear the entered PIN
            updateDots(); // Reset the dots visually
        }
    }

    private void initializeDots() {
        dots = new ArrayList<>();
        dots.add(binding.dot1);
        dots.add(binding.dot2);
        dots.add(binding.dot3);
        dots.add(binding.dot4);
    }

    private void setNumericButtonListeners() {
        View.OnClickListener listener = v -> {
            if (pin.length() < 4) {
                pin.append(((Button) v).getText().toString());
                updateDots();
            }
            // Optional: Automatically check PIN when 4 digits are entered
            if (pin.length() == 4) {
                checkPin(); // Check automatically
            }
        };
        // Assign listener to all number buttons
        binding.btn0.setOnClickListener(listener);
        binding.btn1.setOnClickListener(listener);
        binding.btn2.setOnClickListener(listener);
        binding.btn3.setOnClickListener(listener);
        binding.btn4.setOnClickListener(listener);
        binding.btn5.setOnClickListener(listener);
        binding.btn6.setOnClickListener(listener);
        binding.btn7.setOnClickListener(listener);
        binding.btn8.setOnClickListener(listener);
        binding.btn9.setOnClickListener(listener);
    }

    private void setBackspaceListener() {
        binding.btnBackspace.setOnClickListener(v -> {
            if (pin.length() > 0) {
                pin.deleteCharAt(pin.length() - 1);
                updateDots();
            }
        });
    }

    private void updateDots() {
        // --- Logic to handle dot appearance based on theme ---

        // --- THIS IS THE FIX ---
// Directly get the blue color you want from your colors.xml
        int filledDotColor = ContextCompat.getColor(this, R.color.black); // Make sure you have a color named "blue"
        ColorStateList filledTint = ColorStateList.valueOf(filledDotColor);
// --- END OF FIX ---

        // Loop through the dots
        for (int i = 0; i < dots.size(); i++) {
            ImageView dot = dots.get(i);
            if (i < pin.length()) {
                // Set dot to filled drawable and apply the theme-based tint
                dot.setImageResource(R.drawable.pin_dot_filled); // Ensure this drawable exists
                dot.setImageTintList(filledTint);
            } else {
                // Set dot to empty drawable and remove any specific tint (it will use XML tint)
                dot.setImageResource(R.drawable.pin_dot_empty); // Ensure this drawable exists
                dot.setImageTintList(null); // Let the XML's app:tint="?attr/colorOnBackground" handle the empty color
            }
        }
    }
}
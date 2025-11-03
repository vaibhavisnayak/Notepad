package com.example.notepad;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.example.notepad.databinding.ActivityForgotPinBinding;

public class ForgotPinActivity extends AppCompatActivity {

    private ActivityForgotPinBinding binding;
    private EditText activeEditText;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // --- THIS BLOCK IS CORRECT ---
        SharedPreferences sharedPreferences = getSharedPreferences("Notepad2Prefs", MODE_PRIVATE);
        String themeMode = sharedPreferences.getString("ThemeMode", "Light");

        switch (themeMode) {
            case "Light":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case "Dark":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            default: // "System"
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
        // --- END OF BLOCK ---

        super.onCreate(savedInstanceState);
        binding = ActivityForgotPinBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DBHelper(this);

        binding.etNewPin.setShowSoftInputOnFocus(false);
        binding.etConfirmPin.setShowSoftInputOnFocus(false);

        activeEditText = binding.etNewPin;
        binding.etNewPin.setOnClickListener(v -> activeEditText = binding.etNewPin);
        binding.etConfirmPin.setOnClickListener(v -> activeEditText = binding.etConfirmPin);

        setNumericButtonListeners();
        setBackspaceListener();
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnSubmit.setOnClickListener(v -> {
            String newPin = binding.etNewPin.getText().toString();
            String confirmPin = binding.etConfirmPin.getText().toString();

            if (newPin.length() == 4 && newPin.equals(confirmPin)) {
                String userId = NotepadActivity.CURRENT_USER_ID;
                dbHelper.updateUserPin(userId, newPin);
                Toast.makeText(this, R.string.pin_reset_success, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, EnterPinActivity.class));
                finishAffinity();
            } else if (newPin.length() != 4) {
                Toast.makeText(this, "PIN must be 4 digits", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.pin_mismatch, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- ADDED THIS METHOD ---
    @Override
    protected void onResume() {
        super.onResume();
        // Apply the saved theme settings to this activity
        ThemeHelper.applyTheme(this);
    }
    // --- END OF METHOD ---

    private void setNumericButtonListeners() {
        View.OnClickListener listener = v -> {
            if (activeEditText != null && activeEditText.getText().length() < 4) {
                activeEditText.append(((Button) v).getText().toString());
            }
        };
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
            if (activeEditText != null) {
                String currentText = activeEditText.getText().toString();
                if (currentText.length() > 0) {
                    activeEditText.setText(currentText.substring(0, currentText.length() - 1));
                    activeEditText.setSelection(activeEditText.getText().length());
                }
            }
        });
    }
}
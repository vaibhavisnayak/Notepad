package com.example.notepad;

import android.content.Intent;
import android.content.SharedPreferences; // <-- ADDED
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate; // <-- ADDED
import com.example.notepad.databinding.ActivitySetPinBinding;
import java.util.ArrayList;
import java.util.List;

public class SetPinActivity extends AppCompatActivity {

    private ActivitySetPinBinding binding;
    private final StringBuilder pin = new StringBuilder();
    private List<ImageView> dots;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // --- ADDED THIS ENTIRE BLOCK ---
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
        binding = ActivitySetPinBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initializeDots();
        setNumericButtonListeners();
        setBackspaceListener();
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
                Button button = (Button) v;
                pin.append(button.getText().toString());
                updateDots();

                if (pin.length() == 4) {
                    // Note: You are saving to "NotepadPrefs" here, but customization uses "Notepad2Prefs"
                    // This is for the PIN, so it might be separate intentionally.
                    SharedPreferences.Editor editor = getSharedPreferences("NotepadPrefs", MODE_PRIVATE).edit();
                    editor.putString("pin", pin.toString());
                    editor.apply();

                    Toast.makeText(this, R.string.pin_set_success, Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(this, NotepadActivity.class);
                    startActivity(intent);
                    finishAffinity();
                }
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
            if (pin.length() > 0) {
                pin.deleteCharAt(pin.length() - 1);
                updateDots();
            }
        });
    }

    private void updateDots() {
        for (int i = 0; i < dots.size(); i++) {
            if (i < pin.length()) {
                dots.get(i).setImageResource(R.drawable.pin_dot_filled);
            } else {
                dots.get(i).setImageResource(R.drawable.pin_dot_empty);
            }
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        // This call is correct
        ThemeHelper.applyTheme(this);
    }
}
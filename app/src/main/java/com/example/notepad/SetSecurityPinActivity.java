package com.example.notepad;

import android.content.Intent;
import android.content.SharedPreferences; // <-- ADDED
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate; // <-- ADDED
import com.example.notepad.databinding.ActivitySetPinBinding;
import java.util.ArrayList;
import java.util.List;

public class SetSecurityPinActivity extends AppCompatActivity {

    private ActivitySetPinBinding binding;
    private final StringBuilder pin = new StringBuilder();
    private List<ImageView> dots;
    private String securityQuestion;
    private String securityAnswer;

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

        securityQuestion = getIntent().getStringExtra("SECURITY_QUESTION");
        securityAnswer = getIntent().getStringExtra("SECURITY_ANSWER");

        dots = new ArrayList<>();
        dots.add(binding.dot1);
        dots.add(binding.dot2);
        dots.add(binding.dot3);
        dots.add(binding.dot4);

        setNumericButtonListeners();
        binding.btnBackspace.setOnClickListener(v -> onBackspaceClicked());
        binding.btnGetStarted.setOnClickListener(v -> navigateToIntro());
    }

    private void setNumericButtonListeners() {
        View.OnClickListener listener = v -> {
            if (pin.length() < 4) {
                pin.append(((Button) v).getText().toString());
                updateDots();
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

    private void onBackspaceClicked() {
        if (pin.length() > 0) {
            pin.deleteCharAt(pin.length() - 1);
            updateDots();
        }
    }

    private void updateDots() {
        for (int i = 0; i < dots.size(); i++) {
            dots.get(i).setImageResource(
                    i < pin.length() ? R.drawable.pin_dot_filled : R.drawable.pin_dot_empty
            );
        }
        if (pin.length() == 4) {
            binding.btnGetStarted.setVisibility(View.VISIBLE);
            binding.btnGetStarted.setText("Continue");
        } else {
            binding.btnGetStarted.setVisibility(View.GONE);
        }
    }

    private void navigateToIntro() {
        Intent intent = new Intent(SetSecurityPinActivity.this, IntroActivity.class);
        intent.putExtra("USER_PIN", pin.toString());
        intent.putExtra("SECURITY_QUESTION", securityQuestion);
        intent.putExtra("SECURITY_ANSWER", securityAnswer);
        startActivity(intent);
        finish();
    }
    @Override
    protected void onResume() {
        super.onResume();
        // This call is correct
        ThemeHelper.applyTheme(this);
    }
}
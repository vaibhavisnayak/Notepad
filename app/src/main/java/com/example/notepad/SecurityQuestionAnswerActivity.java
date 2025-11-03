package com.example.notepad;

import android.content.Intent;
import android.content.SharedPreferences; // <-- ADDED
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate; // <-- ADDED
import com.example.notepad.databinding.ActivitySecurityQuestionAnswerBinding;

public class SecurityQuestionAnswerActivity extends AppCompatActivity {
    private ActivitySecurityQuestionAnswerBinding binding;
    private DBHelper dbHelper;
    private String savedAnswer;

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
        binding = ActivitySecurityQuestionAnswerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DBHelper(this);
        String[] securityInfo = dbHelper.getSecurityQuestionAndAnswer(NotepadActivity.CURRENT_USER_ID);

        String question = securityInfo[0];
        savedAnswer = securityInfo[1];

        if (question != null) {
            binding.tvSecurityQuestion.setText(question);
        }

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSubmit.setOnClickListener(v -> {
            String userAnswer = binding.etAnswer.getText().toString().trim();
            if (userAnswer.equalsIgnoreCase(savedAnswer)) {
                Toast.makeText(this, "Answer correct. Please reset your PIN.", Toast.LENGTH_LONG).show();
                startActivity(new Intent(this, ForgotPinActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Incorrect answer. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // This call is correct
        ThemeHelper.applyTheme(this);
    }
}
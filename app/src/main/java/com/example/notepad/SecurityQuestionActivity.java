package com.example.notepad;

import android.content.Intent;
import android.content.SharedPreferences; // <-- ADD THIS
import androidx.appcompat.app.AppCompatDelegate; // <-- ADD THIS
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.notepad.databinding.ActivitySecuritySetQuestionBinding;

public class SecurityQuestionActivity extends AppCompatActivity {

    private ActivitySecuritySetQuestionBinding binding;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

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

        dbHelper = new DBHelper(this);

        // This check is now mainly in SplashActivity, but it's good practice here too.
        if (dbHelper.isSetupComplete()) {
            Intent intent = new Intent(this, EnterPinActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        binding = ActivitySecuritySetQuestionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.security_questions, android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerQuestions.setAdapter(adapter);

        binding.btnContinue.setOnClickListener(v -> {
            String selectedQuestion = binding.spinnerQuestions.getSelectedItem().toString();
            String answer = binding.etAnswer.getText().toString().trim();
            if (answer.isEmpty()) {
                Toast.makeText(this, "Please enter an answer", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, SetSecurityPinActivity.class);
            intent.putExtra("SECURITY_QUESTION", selectedQuestion);
            intent.putExtra("SECURITY_ANSWER", answer);
            startActivity(intent);
        });
    }
    @Override
    protected void onResume() {
        super.onResume();

        // Apply the saved theme settings to this activity
        ThemeHelper.applyTheme(this);
    }
}
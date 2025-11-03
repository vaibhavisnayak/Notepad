package com.example.notepad;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.notepad.databinding.ActivityIntroBinding;
import com.example.notepad.ThemeHelper;

public class IntroActivity extends AppCompatActivity {

    private ActivityIntroBinding binding;
    private int currentPage = 1;
    private String userPin;
    private String securityQuestion;
    private String securityAnswer;
    private DBHelper dbHelper;

    // Total number of pages in our guide
    private static final int TOTAL_PAGES = 5; // MODIFIED: Was 6

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // --- Theme loading block ---
        SharedPreferences sharedPreferences = getSharedPreferences("Notepad2Prefs", MODE_PRIVATE);
        String themeMode = sharedPreferences.getString("ThemeMode", "Light");
        switch (themeMode) {
            case "Light":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case "Dark":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
        // --- End of block ---

        super.onCreate(savedInstanceState);
        binding = ActivityIntroBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DBHelper(this);

        Intent intent = getIntent();
        userPin = intent.getStringExtra("USER_PIN");
        securityQuestion = intent.getStringExtra("SECURITY_QUESTION");
        securityAnswer = intent.getStringExtra("SECURITY_ANSWER");

        // Set the content for the very first page
        updatePageContent();

        binding.btnSkip.setOnClickListener(v -> saveCredentialsAndNavigateToMainApp());
        binding.btnNext.setOnClickListener(v -> {
            if (currentPage < TOTAL_PAGES) {
                currentPage++;
                updatePageContent();
            } else {
                // This is the "Get Started" click
                saveCredentialsAndNavigateToMainApp();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        ThemeHelper.applyTheme(this);
    }

    private void updatePageContent() {
        // This function now controls all page content
        switch (currentPage) {
            case 1:
                // MODIFIED: Home Page (was case 2)
                binding.ivIntroImage.setVisibility(View.VISIBLE); // Ensure image is visible
                binding.ivIntroImage.setImageResource(R.drawable.intro_home);
                binding.tvIntroText.setText(R.string.intro_text_2);
                binding.btnNext.setText("Next"); // Ensure text is "Next"
                break;
            case 2:
                // MODIFIED: Note/Todo/Dairy Page (was case 3)
                binding.ivIntroImage.setVisibility(View.VISIBLE);
                binding.ivIntroImage.setImageResource(R.drawable.intro_notes);
                binding.tvIntroText.setText(R.string.intro_text_3);
                break;
            case 3:
                // MODIFIED: Customization Page (was case 4)
                binding.ivIntroImage.setVisibility(View.VISIBLE);
                binding.ivIntroImage.setImageResource(R.drawable.intro_themes);
                binding.tvIntroText.setText(R.string.intro_text_4);
                break;
            case 4:
                // MODIFIED: Trash Bin Page (was case 5)
                binding.ivIntroImage.setVisibility(View.VISIBLE);
                binding.ivIntroImage.setImageResource(R.drawable.intro_trash);
                binding.tvIntroText.setText(R.string.intro_text_5);
                break;
            case 5:
                // MODIFIED: Final Page (was case 6)
                binding.ivIntroImage.setVisibility(View.GONE); // Hide the image on the last page
                binding.tvIntroText.setText(R.string.intro_text_6);
                binding.btnNext.setText("Get Started");
                break;
        }
    }

    private void saveCredentialsAndNavigateToMainApp() {
        if (userPin != null && securityQuestion != null && securityAnswer != null) {
            dbHelper.saveUserSetup(NotepadActivity.CURRENT_USER_ID, userPin, securityQuestion, securityAnswer);
            Toast.makeText(this, "Setup Complete!", Toast.LENGTH_SHORT).show();
        }
        Intent intent = new Intent(IntroActivity.this, NotepadActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
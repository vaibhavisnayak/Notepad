package com.example.notepad;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.notepad.ThemeHelper;

public class DairyEditActivity extends AppCompatActivity {

    private EditText etEditTitle, etEditContent;
    private DBHelper dbHelper;
    private DiaryEntry entryToEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // --- ADD THIS ENTIRE BLOCK ---
        SharedPreferences sharedPreferences = getSharedPreferences("Notepad2Prefs", MODE_PRIVATE);
        // Default to "Light" if no setting is saved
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
        setContentView(R.layout.activity_dairy_edit);

        dbHelper = new DBHelper(this);

        etEditTitle = findViewById(R.id.etEditTitle);
        etEditContent = findViewById(R.id.etEditContent);
        Button btnSaveChanges = findViewById(R.id.btnSaveChanges);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("ENTRY_TO_EDIT")) {
            entryToEdit = intent.getParcelableExtra("ENTRY_TO_EDIT");
            if (entryToEdit != null) {
                etEditTitle.setText(entryToEdit.getTitle());
                etEditContent.setText(entryToEdit.getContent());
            }
        }

        btnSaveChanges.setOnClickListener(v -> saveChanges());
        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Apply the saved theme settings to this activity
        ThemeHelper.applyTheme(this);
    }

    private void saveChanges() {
        if (entryToEdit == null) {
            finish();
            return;
        }

        String updatedTitle = etEditTitle.getText().toString().trim();
        String updatedContent = etEditContent.getText().toString().trim();

        entryToEdit.setTitle(updatedTitle);
        entryToEdit.setContent(updatedContent);

        dbHelper.updateDiaryEntry(entryToEdit);
        finish();
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(getApplicationContext(), NotepadActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_settings) {
                startActivity(new Intent(getApplicationContext(), customizationActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}
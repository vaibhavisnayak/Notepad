package com.example.notepad;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.notepad.databinding.ActivityNotepadBinding;

public class NotepadActivity extends AppCompatActivity {

    public static final String CURRENT_USER_ID = "default_user";

    private ActivityNotepadBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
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
        binding = ActivityNotepadBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.ivSettings.setOnClickListener(v ->
                startActivity(new Intent(NotepadActivity.this, customizationActivity.class))
        );
        binding.btnTodoList.setOnClickListener(v ->
                startActivity(new Intent(NotepadActivity.this, TodoListActivity.class))
        );
        binding.btntrash.setOnClickListener(v ->
                startActivity(new Intent(NotepadActivity.this, TrashBinActivity.class))
        );
        binding.btnnote.setOnClickListener(v ->
                startActivity(new Intent(NotepadActivity.this, SortActivity.class))
        );
        binding.btndairy.setOnClickListener(v ->
                startActivity(new Intent(NotepadActivity.this, DairyListActivity.class))
        );
    }

    // --- ADDED THIS METHOD ---
    @Override
    protected void onResume() {
        super.onResume();
        // Apply the saved theme settings to this activity
        ThemeHelper.applyTheme(this);
    }
    // --- END OF METHOD ---
}
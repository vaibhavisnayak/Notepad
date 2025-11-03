package com.example.notepad;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;

// Import ThemeHelper, adjust package if necessary
import com.example.notepad.ThemeHelper;

public class DairyListActivity extends AppCompatActivity implements DiaryAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private DiaryAdapter adapter;
    private List<DiaryEntry> diaryEntries;
    private DBHelper dbHelper;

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
        setContentView(R.layout.activity_dairy_list);

        dbHelper = new DBHelper(this);
        diaryEntries = new ArrayList<>();

        recyclerView = findViewById(R.id.diaryRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DiaryAdapter(diaryEntries, this);
        recyclerView.setAdapter(adapter);

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(DairyListActivity.this, DairyActivity.class));
        });

        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Apply the saved theme settings to this activity
        ThemeHelper.applyTheme(this);

        loadDiaryEntries();
    }

    private void loadDiaryEntries() {
        String userId = NotepadActivity.CURRENT_USER_ID;
        List<DiaryEntry> updatedEntries = dbHelper.getAllDiaryEntries(userId);
        diaryEntries.clear();
        diaryEntries.addAll(updatedEntries);
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onEditClick(int position) {
        DiaryEntry entryToEdit = diaryEntries.get(position);
        Intent intent = new Intent(this, DairyEditActivity.class);
        intent.putExtra("ENTRY_TO_EDIT", entryToEdit);
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(int position) {
        String userId = NotepadActivity.CURRENT_USER_ID;
        DiaryEntry entryToDelete = diaryEntries.get(position);
        dbHelper.deleteDiaryEntryAndMoveToTrash(entryToDelete, userId);
        diaryEntries.remove(position);
        adapter.notifyItemRemoved(position);
        Toast.makeText(this, "Entry moved to trash", Toast.LENGTH_SHORT).show();
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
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
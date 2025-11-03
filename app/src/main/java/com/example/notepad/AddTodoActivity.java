package com.example.notepad;

import android.content.Intent;
import android.content.SharedPreferences; // <-- ADDED
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate; // <-- ADDED
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;

public class AddTodoActivity extends AppCompatActivity {

    private EditText etTaskName;
    private LinearLayout checkboxContainer;
    private Button btnSave;
    private DBHelper dbHelper;
    private final List<TodoItem> newItemsList = new ArrayList<>();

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
        setContentView(R.layout.activity_add_todo);

        dbHelper = new DBHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar_add);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etTaskName = findViewById(R.id.etTaskName);
        checkboxContainer = findViewById(R.id.checkboxContainer);
        btnSave = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> {
            if (newItemsList.isEmpty()) {
                Toast.makeText(this, "Add at least one task using the '+' button", Toast.LENGTH_SHORT).show();
                return;
            }
            String userId = NotepadActivity.CURRENT_USER_ID;
            for (TodoItem item : newItemsList) {
                dbHelper.addTodo(item, userId);
            }
            finish();
        });

        setupBottomNavigation();
    }

    // --- ADDED THIS METHOD ---
    @Override
    protected void onResume() {
        super.onResume();
        // Apply the saved theme settings to this activity
        ThemeHelper.applyTheme(this);
    }
    // --- END OF METHOD ---

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_todolist, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        if (item.getItemId() == R.id.action_add) {
            addTemporaryTask();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void addTemporaryTask() {
        String taskName = etTaskName.getText().toString().trim();
        if (taskName.isEmpty()) {
            etTaskName.setError("Task name cannot be empty");
            return;
        }

        TodoItem newItem = new TodoItem(taskName);
        newItemsList.add(newItem);

        CheckBox cb = new CheckBox(this);
        cb.setText(taskName);
        cb.setEnabled(false);
        checkboxContainer.addView(cb);

        etTaskName.setText("");
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(AddTodoActivity.this, NotepadActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (itemId == R.id.nav_settings) {
                Intent intent = new Intent(AddTodoActivity.this, customizationActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }
}
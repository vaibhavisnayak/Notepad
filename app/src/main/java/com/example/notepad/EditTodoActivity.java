package com.example.notepad;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;


public class EditTodoActivity extends AppCompatActivity {

    private EditText etEditTask;
    private Button btnDoneEdit;
    private long taskId = -1;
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
        setContentView(R.layout.activity_edit_todo);

        dbHelper = new DBHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar_edit);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etEditTask = findViewById(R.id.etEditTask);
        btnDoneEdit = findViewById(R.id.btnDoneEdit);

        Intent intent = getIntent();
        String currentTaskText = intent.getStringExtra("task_text");
        taskId = intent.getLongExtra("task_id", -1);

        if (currentTaskText != null) {
            etEditTask.setText(currentTaskText);
            etEditTask.setSelection(currentTaskText.length());
        }

        btnDoneEdit.setOnClickListener(v -> {
            String updatedTaskText = etEditTask.getText().toString().trim();
            if (taskId != -1 && !updatedTaskText.isEmpty()) {
                TodoItem updatedItem = new TodoItem(taskId, updatedTaskText, false);
                dbHelper.updateTodo(updatedItem);
                finish();
            } else {
                finish();
            }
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
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(EditTodoActivity.this, NotepadActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (itemId == R.id.nav_settings) {
                Intent intent = new Intent(EditTodoActivity.this, customizationActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }
}
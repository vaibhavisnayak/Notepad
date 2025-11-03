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

public class TodoListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TodoAdapter adapter;
    private List<TodoItem> todoList;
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
        // --- END OF THEME LOGIC ---

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_todo_list);

        dbHelper = new DBHelper(this);
        recyclerView = findViewById(R.id.recyclerTodos);
        todoList = new ArrayList<>();

        adapter = new TodoAdapter(todoList, new TodoAdapter.TodoItemListener() {
            @Override
            public void onEdit(int position) {
                TodoItem item = todoList.get(position);
                Intent intent = new Intent(TodoListActivity.this, EditTodoActivity.class);
                intent.putExtra("task_id", item.getId());
                intent.putExtra("task_text", item.getTitle());
                startActivity(intent);
            }

            @Override
            public void onDelete(int position) {
                String userId = NotepadActivity.CURRENT_USER_ID;
                TodoItem itemToDelete = todoList.get(position);
                dbHelper.deleteTodoAndMoveToTrash(itemToDelete, userId);
                todoList.remove(position);
                adapter.notifyItemRemoved(position);
            }

            @Override
            public void onCheckboxToggled(int position, boolean isChecked) {
                TodoItem item = todoList.get(position);
                item.setCompleted(isChecked);
                dbHelper.updateTodo(item);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        Button btnAddTodo = findViewById(R.id.btnAddTodo);
        btnAddTodo.setOnClickListener(v -> {
            startActivity(new Intent(TodoListActivity.this, AddTodoActivity.class));
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(TodoListActivity.this, NotepadActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (itemId == R.id.nav_settings) {
                Intent intent = new Intent(TodoListActivity.this, customizationActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // --- ADDED THIS LINE ---
        ThemeHelper.applyTheme(this);
        // --- END ---

        refreshTodoList();
    }

    private void refreshTodoList() {
        String userId = NotepadActivity.CURRENT_USER_ID;
        List<TodoItem> updatedList = dbHelper.getAllTodos(userId);

        // This Toast is helpful for debugging, you can remove it if you want
        Toast.makeText(this, "Loaded " + updatedList.size() + " items", Toast.LENGTH_SHORT).show();

        todoList.clear();
        todoList.addAll(updatedList);
        adapter.notifyDataSetChanged();
    }
}
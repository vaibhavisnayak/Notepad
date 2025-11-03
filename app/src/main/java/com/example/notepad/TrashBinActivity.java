package com.example.notepad;

import android.content.SharedPreferences; // <-- ADDED
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate; // <-- ADDED
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

import com.example.notepad.TrashItem;
import com.example.notepad.ThemeHelper;


public class TrashBinActivity extends AppCompatActivity {

    private RecyclerView trashRecyclerView;
    private TrashAdapter trashAdapter;
    private LinearLayout emptyTrashView;
    private DBHelper dbHelper;

    private List<TrashItem> currentList;
    private TextView tabNotes, tabToDo, tabDiary;

    private TrashType currentTabType;
    private TextView currentSelectedTab;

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
        setContentView(R.layout.activity_trash_bin);

        dbHelper = new DBHelper(this);

        trashRecyclerView = findViewById(R.id.trashRecyclerView);
        emptyTrashView = findViewById(R.id.emptyTrashView);
        tabNotes = findViewById(R.id.tabNotes);
        tabToDo = findViewById(R.id.tabToDoList);
        tabDiary = findViewById(R.id.tabDiary);
        ImageView backArrow = findViewById(R.id.backArrow);

        backArrow.setOnClickListener(v -> finish());
        currentList = new ArrayList<>();
        currentSelectedTab = tabNotes; // Set default
        currentTabType = TrashType.NOTE; // Set default

        setupRecyclerView();
        setupTabs();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // This call is correct
        ThemeHelper.applyTheme(this);
        // Refresh the current tab data and colors
        tabNotes.post(() -> selectTab(currentSelectedTab));
    }


    private void setupRecyclerView() {
        trashRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        TrashAdapter.OnItemActionClickListener listener = new TrashAdapter.OnItemActionClickListener() {
            @Override
            public void onRestoreClick(int position) {
                try {
                    TrashItem item = currentList.get(position);
                    String userId = NotepadActivity.CURRENT_USER_ID;
                    switch (item.getType()) {
                        case NOTE:
                            dbHelper.restoreNote(item.getId(), userId);
                            break;
                        case TODO:
                            dbHelper.restoreTodo(item.getId(), userId);
                            break;
                        case DIARY:
                            dbHelper.restoreDiary(item.getId(), userId);
                            break;
                    }
                    currentList.remove(position);
                    trashAdapter.notifyItemRemoved(position);
                    trashAdapter.notifyItemRangeChanged(position, currentList.size());
                    checkEmptyState();
                    Toast.makeText(TrashBinActivity.this, "Item restored.", Toast.LENGTH_SHORT).show();
                } catch (IndexOutOfBoundsException e) {}
            }

            @Override
            public void onDeleteClick(int position) {
                try {
                    TrashItem item = currentList.get(position);
                    switch (item.getType()) {
                        case NOTE:
                            dbHelper.deleteNoteFromTrash(item.getId());
                            break;
                        case TODO:
                            dbHelper.deleteTodoFromTrash(item.getId());
                            break;
                        case DIARY:
                            dbHelper.deleteDiaryFromTrash(item.getId());
                            break;
                    }
                    currentList.remove(position);
                    trashAdapter.notifyItemRemoved(position);
                    trashAdapter.notifyItemRangeChanged(position, currentList.size());
                    checkEmptyState();
                    Toast.makeText(TrashBinActivity.this, "Deleted permanently.", Toast.LENGTH_SHORT).show();
                } catch (IndexOutOfBoundsException e) {}
            }
        };
        trashAdapter = new TrashAdapter(new ArrayList<>(), listener);
        trashRecyclerView.setAdapter(trashAdapter);
    }

    private void setupTabs() {
        tabNotes.setOnClickListener(v -> selectTab(tabNotes));
        tabToDo.setOnClickListener(v -> selectTab(tabToDo));
        tabDiary.setOnClickListener(v -> selectTab(tabDiary));
    }

    private void selectTab(TextView selectedTab) {
        currentSelectedTab = selectedTab;
        resetTabs();

        int themeColor = ThemeHelper.getButtonColor(this);
        selectedTab.setBackgroundColor(themeColor);
        selectedTab.setTypeface(null, Typeface.BOLD);
        // Make sure the selected tab's text color is readable
        selectedTab.setTextColor(Color.WHITE); // Assuming button text color is white

        String userId = NotepadActivity.CURRENT_USER_ID;

        if (selectedTab.getId() == R.id.tabNotes) {
            currentTabType = TrashType.NOTE;
            currentList = dbHelper.getTrashedNotes(userId);
        } else if (selectedTab.getId() == R.id.tabToDoList) {
            currentTabType = TrashType.TODO;
            currentList = dbHelper.getTrashedTodos(userId);
        } else { // Diary
            currentTabType = TrashType.DIARY;
            currentList = dbHelper.getTrashedDiary(userId);
        }

        trashAdapter.updateData(currentList);
        checkEmptyState();

        // Re-apply text color to unselected tabs
        int textColor = ThemeHelper.getTextColor(this);
        if (currentSelectedTab != tabNotes) tabNotes.setTextColor(textColor);
        if (currentSelectedTab != tabToDo) tabToDo.setTextColor(textColor);
        if (currentSelectedTab != tabDiary) tabDiary.setTextColor(textColor);
    }

    private void resetTabs() {
        int textColor = ThemeHelper.getTextColor(this); // Get default text color
        tabNotes.setBackgroundColor(Color.TRANSPARENT);
        tabNotes.setTypeface(null, Typeface.NORMAL);
        tabNotes.setTextColor(textColor); // Reset text color
        tabToDo.setBackgroundColor(Color.TRANSPARENT);
        tabToDo.setTypeface(null, Typeface.NORMAL);
        tabToDo.setTextColor(textColor); // Reset text color
        tabDiary.setBackgroundColor(Color.TRANSPARENT);
        tabDiary.setTypeface(null, Typeface.NORMAL);
        tabDiary.setTextColor(textColor); // Reset text color
    }

    private void checkEmptyState() {
        if (currentList.isEmpty()) {
            trashRecyclerView.setVisibility(View.GONE);
            emptyTrashView.setVisibility(View.VISIBLE);
        } else {
            trashRecyclerView.setVisibility(View.VISIBLE);
            emptyTrashView.setVisibility(View.GONE);
        }
    }
}
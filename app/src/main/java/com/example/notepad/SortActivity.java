package com.example.notepad;

import android.content.Intent;
import android.content.SharedPreferences; // Import SharedPreferences
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate; // Import AppCompatDelegate
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// Import ThemeHelper
import com.example.notepad.ThemeHelper;

public class SortActivity extends AppCompatActivity {

    private LinearLayout noteContainer;
    private EditText etSearch;
    private Button btnSort, btnAddNote;
    private List<Note> notes = new ArrayList<>();
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // --- ADDED THEME SETUP BLOCK ---
        // Reads theme settings saved by customizationActivity
        SharedPreferences sharedPreferences = getSharedPreferences("Notepad2Prefs", MODE_PRIVATE);
        // Defaults to "Light" if no setting is found
        String themeMode = sharedPreferences.getString("ThemeMode", "Light");

        // Applies the Light/Dark mode setting before the layout is created
        switch (themeMode) {
            case "Light":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case "Dark":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            default: // Handles "System" or any unexpected value
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
        // --- END OF THEME SETUP BLOCK ---

        super.onCreate(savedInstanceState);
        // --- Setting the correct layout for SortActivity ---
        setContentView(R.layout.activity_sort); // Make sure this layout file exists

        dbHelper = new DBHelper(this);

        // Find views using IDs from activity_sort.xml
        noteContainer = findViewById(R.id.noteContainer);
        etSearch = findViewById(R.id.etSearch);
        btnSort = findViewById(R.id.btnSort);
        btnAddNote = findViewById(R.id.btnAddNote);

        // --- All your existing listeners and logic remain unchanged ---
        btnAddNote.setOnClickListener(v -> {
            // Navigates to AddNoteActivity as before
            startActivity(new Intent(SortActivity.this, AddNoteActivity.class));
        });

        btnSort.setOnClickListener(v -> {
            if (notes != null) { // Added null check for safety
                Collections.sort(notes, Comparator.comparing(n -> n.title != null ? n.title.toLowerCase() : "")); // Added null check for title
                renderNotes(notes);
            }
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                filterNotes(s.toString());
            }
        });

        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // --- Apply custom theme colors and font size ---
        // This helper reads the saved preferences and applies them to all views
        ThemeHelper.applyTheme(this);
        // --- Load data after theme is applied ---
        loadNotesFromDb();
    }

    private void loadNotesFromDb() {
        String userId = NotepadActivity.CURRENT_USER_ID;
        // Fetch notes from the database
        this.notes = dbHelper.getAllNotes(userId);
        // Display the notes (this will use the theme applied in onResume)
        renderNotes(this.notes);
    }

    private void renderNotes(List<Note> noteList) {
        noteContainer.removeAllViews();
        // Check if the list is not null before iterating
        if (noteList != null) {
            for (Note note : noteList) {
                // Add each note view to the container
                addNoteView(note);
            }
        }
    }

    private void addNoteView(Note note) {
        // Inflate the layout for a single note item
        // Make sure R.layout.list_item_note exists and is the correct layout
        View noteView = LayoutInflater.from(this).inflate(R.layout.note_item, noteContainer, false);

        // Find views within the inflated item layout
        TextView tvTitle = noteView.findViewById(R.id.tvTitle);
        TextView tvContent = noteView.findViewById(R.id.tvContent);
        ImageView btnEdit = noteView.findViewById(R.id.btnEdit);
        ImageView btnDelete = noteView.findViewById(R.id.btnDelete);

        // Set the text for title and content
        tvTitle.setText(note.title);
        tvContent.setText(note.content);

        // Set listeners for edit and delete buttons
        btnEdit.setOnClickListener(v -> showEditNoteDialog(note));
        btnDelete.setOnClickListener(v -> {
            String userId = NotepadActivity.CURRENT_USER_ID;
            // Move the note to trash in the database
            dbHelper.deleteNoteAndMoveToTrash(note, userId);
            // Reload the notes from the database to refresh the list
            loadNotesFromDb();
        });

        // Add the created note view to the main container
        noteContainer.addView(noteView);

        // --- Re-apply theme specifically to the newly added view ---
        // This ensures dynamically added views also get themed correctly.
        int textColor = ThemeHelper.getTextColor(this);
        float fontSize = ThemeHelper.getFontSize(this);
        ThemeHelper.applyTextAndFontSize(noteView, textColor, fontSize);
        // Note: Button colors within the note item might need specific handling if they use the accent color.
    }

    private void showEditNoteDialog(Note note) {
        // Inflate the layout for the edit dialog
        // Make sure R.layout.dialog_add_note exists and is the correct layout
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_note, null);

        // Apply theme styles to the dialog's views manually
        if (dialogView != null) {
            int textColor = ThemeHelper.getTextColor(this);
            float fontSize = ThemeHelper.getFontSize(this);
            // Apply text color and font size to the dialog's views
            ThemeHelper.applyTextAndFontSize(dialogView, textColor, fontSize);
        }

        // Find EditText fields in the dialog layout
        EditText etTitle = dialogView.findViewById(R.id.etNoteTitle);
        EditText etContent = dialogView.findViewById(R.id.etNoteContent);
        // Pre-fill the fields with the current note data
        etTitle.setText(note.title);
        etContent.setText(note.content);

        // Build and show the dialog
        new MaterialAlertDialogBuilder(this)
                .setTitle("Edit Note")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    // Update the note object with new data from EditText fields
                    note.title = etTitle.getText().toString().trim();
                    note.content = etContent.getText().toString().trim();
                    // Update the note in the database
                    dbHelper.updateNote(note);
                    // Reload notes to reflect changes in the list
                    loadNotesFromDb();
                })
                .setNegativeButton("Cancel", null) // No action on cancel
                .show();
    }

    private void filterNotes(String query) {
        List<Note> filtered = new ArrayList<>();
        // Ensure notes list is not null before filtering
        if (this.notes != null) {
            for (Note note : this.notes) {
                // Check if title is not null before calling toLowerCase()
                if (note.title != null && note.title.toLowerCase().contains(query.toLowerCase())) {
                    filtered.add(note);
                }
            }
        }
        // Display the filtered list
        renderNotes(filtered);
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        // Set the home item as selected (adjust if needed for this activity)
        // bottomNav.setSelectedItemId(R.id.nav_notes); // Example if you have a specific notes icon

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            // Handle navigation to Home (NotepadActivity)
            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(SortActivity.this, NotepadActivity.class);
                // Clear the back stack and bring NotepadActivity to the front
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish(); // Close SortActivity
                return true;
                // Handle navigation to Settings (customizationActivity)
            } else if (itemId == R.id.nav_settings) {
                Intent intent = new Intent(SortActivity.this, customizationActivity.class);
                startActivity(intent);
                // Decide whether to finish SortActivity or allow returning
                // finish(); // Uncomment if you want to close SortActivity when going to settings
                return true;
            }
            // Add other cases for different bottom navigation items if necessary
            return false;
        });
    }

    // Static inner class for Note data structure (remains unchanged)
    static class Note {
        long id;
        String title;
        String content;
        Note(String title, String content) { this.title = title; this.content = content; }
        Note(long id, String title, String content) { this.id = id; this.title = title; this.content = content; }
    }
}
package com.example.notepad;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "secure_notepad.db";
    private static final int DATABASE_VERSION = 1;

    // Users Table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_PIN = "pin";
    public static final String COLUMN_SECURITY_QUESTION = "security_question";
    public static final String COLUMN_SECURITY_ANSWER = "security_answer";

    // Todos Table
    public static final String TABLE_TODOS = "todos";
    public static final String COLUMN_TODO_ID = "id";
    public static final String COLUMN_TODO_TITLE = "title";
    public static final String COLUMN_TODO_DONE = "done";

    // Diary Table
    public static final String TABLE_DIARY = "diary";
    public static final String COLUMN_DIARY_ID = "id";
    public static final String COLUMN_DIARY_TITLE = "title";
    public static final String COLUMN_DIARY_CONTENT = "content";
    public static final String COLUMN_DIARY_DATE = "date";

    // Notes Table
    public static final String TABLE_NOTES = "notes";
    public static final String COLUMN_NOTE_ID = "id";
    public static final String COLUMN_NOTE_TITLE = "title";
    public static final String COLUMN_NOTE_CONTENT = "content";

    // Trash Tables
    public static final String TABLE_TRASH_NOTES = "trash_notes";
    public static final String TABLE_TRASH_TODOS = "trash_todos";
    public static final String TABLE_TRASH_DIARY = "trash_diary";
    public static final String COLUMN_TRASH_ORIG_ID = "orig_id";
    public static final String COLUMN_TRASH_DELETED_AT = "deleted_at";

    // --- NEW: Settings Table ---
    public static final String TABLE_SETTINGS = "settings";
    // COLUMN_USER_ID is already defined
    public static final String COLUMN_THEME_MODE = "theme_mode"; // "light" or "dark"
    public static final String COLUMN_THEME_COLOR = "theme_color"; // "purple", "blue", "green", "red"
    public static final String COLUMN_FONT_SIZE = "font_size"; // "small", "medium", "large"


    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " TEXT PRIMARY KEY,"
                + COLUMN_PIN + " TEXT,"
                + COLUMN_SECURITY_QUESTION + " TEXT,"
                + COLUMN_SECURITY_ANSWER + " TEXT" + ")";

        String CREATE_TODOS_TABLE = "CREATE TABLE " + TABLE_TODOS + "("
                + COLUMN_TODO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_ID + " TEXT,"
                + COLUMN_TODO_TITLE + " TEXT,"
                + COLUMN_TODO_DONE + " INTEGER DEFAULT 0" + ")";

        String CREATE_DIARY_TABLE = "CREATE TABLE " + TABLE_DIARY + "("
                + COLUMN_DIARY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_ID + " TEXT,"
                + COLUMN_DIARY_TITLE + " TEXT,"
                + COLUMN_DIARY_CONTENT + " TEXT,"
                + COLUMN_DIARY_DATE + " TEXT" + ")";

        String CREATE_NOTES_TABLE = "CREATE TABLE " + TABLE_NOTES + "("
                + COLUMN_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_ID + " TEXT,"
                + COLUMN_NOTE_TITLE + " TEXT,"
                + COLUMN_NOTE_CONTENT + " TEXT" + ")";

        String CREATE_TRASH_TODOS_TABLE = "CREATE TABLE " + TABLE_TRASH_TODOS + "("
                + COLUMN_TODO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_ID + " TEXT,"
                + COLUMN_TRASH_ORIG_ID + " INTEGER,"
                + COLUMN_TODO_TITLE + " TEXT,"
                + COLUMN_TRASH_DELETED_AT + " TEXT" + ")";

        String CREATE_TRASH_DIARY_TABLE = "CREATE TABLE " + TABLE_TRASH_DIARY + "("
                + COLUMN_DIARY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_ID + " TEXT,"
                + COLUMN_TRASH_ORIG_ID + " INTEGER,"
                + COLUMN_DIARY_TITLE + " TEXT,"
                + COLUMN_DIARY_CONTENT + " TEXT,"
                + COLUMN_DIARY_DATE + " TEXT,"
                + COLUMN_TRASH_DELETED_AT + " TEXT" + ")";

        String CREATE_TRASH_NOTES_TABLE = "CREATE TABLE " + TABLE_TRASH_NOTES + "("
                + COLUMN_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_ID + " TEXT,"
                + COLUMN_TRASH_ORIG_ID + " INTEGER,"
                + COLUMN_NOTE_TITLE + " TEXT,"
                + COLUMN_NOTE_CONTENT + " TEXT,"
                + COLUMN_TRASH_DELETED_AT + " TEXT" + ")";

        // --- NEW: Create Settings Table ---
        String CREATE_SETTINGS_TABLE = "CREATE TABLE " + TABLE_SETTINGS + "("
                + COLUMN_USER_ID + " TEXT PRIMARY KEY,"
                + COLUMN_THEME_MODE + " TEXT,"
                + COLUMN_THEME_COLOR + " TEXT,"
                + COLUMN_FONT_SIZE + " TEXT" + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_TODOS_TABLE);
        db.execSQL(CREATE_DIARY_TABLE);
        db.execSQL(CREATE_NOTES_TABLE);
        db.execSQL(CREATE_TRASH_TODOS_TABLE);
        db.execSQL(CREATE_TRASH_DIARY_TABLE);
        db.execSQL(CREATE_TRASH_NOTES_TABLE);
        db.execSQL(CREATE_SETTINGS_TABLE); // --- NEW ---
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TODOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DIARY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRASH_TODOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRASH_DIARY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRASH_NOTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SETTINGS); // --- NEW ---
        onCreate(db);
    }

    // --- User and Security Methods ---
    public boolean isSetupComplete() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS, null);
        boolean setupComplete = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return setupComplete;
    }

    public void saveUserSetup(String userId, String pin, String question, String answer) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, userId);
        values.put(COLUMN_PIN, pin);
        values.put(COLUMN_SECURITY_QUESTION, question);
        values.put(COLUMN_SECURITY_ANSWER, answer);
        db.insert(TABLE_USERS, null, values);
        db.close();
    }

    public String getPin(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_PIN}, COLUMN_USER_ID + "=?",
                new String[]{userId}, null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            String pin = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PIN));
            cursor.close();
            db.close();
            return pin;
        }
        if (cursor != null) cursor.close();
        db.close();
        return null;
    }

    public void updateUserPin(String userId, String newPin) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PIN, newPin);
        db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", new String[]{userId});
        db.close();
    }

    public String[] getSecurityQuestionAndAnswer(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] result = new String[2];
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_SECURITY_QUESTION, COLUMN_SECURITY_ANSWER},
                COLUMN_USER_ID + "=?", new String[]{userId}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            result[0] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SECURITY_QUESTION));
            result[1] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SECURITY_ANSWER));
        }
        if (cursor != null) cursor.close();
        db.close();
        return result;
    }


    // --- To-Do Methods ---
    public void addTodo(TodoItem todo, String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, userId);
        values.put(COLUMN_TODO_TITLE, todo.getTitle());
        values.put(COLUMN_TODO_DONE, todo.isCompleted() ? 1 : 0);
        db.insert(TABLE_TODOS, null, values);
        db.close();
    }

    public List<TodoItem> getAllTodos(String userId) {
        List<TodoItem> todoList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TODOS, null, COLUMN_USER_ID + "=?", new String[]{userId}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TODO_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TODO_TITLE));
                boolean done = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TODO_DONE)) == 1;
                todoList.add(new TodoItem(id, title, done));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return todoList;
    }

    public void updateTodo(TodoItem todo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TODO_TITLE, todo.getTitle());
        values.put(COLUMN_TODO_DONE, todo.isCompleted() ? 1 : 0);
        db.update(TABLE_TODOS, values, COLUMN_TODO_ID + " = ?", new String[]{String.valueOf(todo.getId())});
        db.close();
    }

    public void deleteTodoAndMoveToTrash(TodoItem todo, String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues trashValues = new ContentValues();
        trashValues.put(COLUMN_USER_ID, userId);
        trashValues.put(COLUMN_TRASH_ORIG_ID, todo.getId());
        trashValues.put(COLUMN_TODO_TITLE, todo.getTitle());
        trashValues.put(COLUMN_TRASH_DELETED_AT, new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date()));
        db.insert(TABLE_TRASH_TODOS, null, trashValues);
        db.delete(TABLE_TODOS, COLUMN_TODO_ID + " = ?", new String[]{String.valueOf(todo.getId())});
        db.close();
    }

    // --- Diary Methods ---
    public void addDiaryEntry(DiaryEntry entry, String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, userId);
        values.put(COLUMN_DIARY_TITLE, entry.getTitle());
        values.put(COLUMN_DIARY_CONTENT, entry.getContent());
        values.put(COLUMN_DIARY_DATE, entry.getDate());
        db.insert(TABLE_DIARY, null, values);
        db.close();
    }

    public List<DiaryEntry> getAllDiaryEntries(String userId) {
        List<DiaryEntry> entryList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DIARY, null, COLUMN_USER_ID + "=?", new String[]{userId}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_DIARY_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIARY_TITLE));
                String content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIARY_CONTENT));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIARY_DATE));
                entryList.add(new DiaryEntry(id, title, date, content));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return entryList;
    }

    public void updateDiaryEntry(DiaryEntry entry) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DIARY_TITLE, entry.getTitle());
        values.put(COLUMN_DIARY_CONTENT, entry.getContent());
        db.update(TABLE_DIARY, values, COLUMN_DIARY_ID + " = ?", new String[]{String.valueOf(entry.getId())});
        db.close();
    }

    public void deleteDiaryEntryAndMoveToTrash(DiaryEntry entry, String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues trashValues = new ContentValues();
        trashValues.put(COLUMN_USER_ID, userId);
        trashValues.put(COLUMN_TRASH_ORIG_ID, entry.getId());
        trashValues.put(COLUMN_DIARY_TITLE, entry.getTitle());
        trashValues.put(COLUMN_DIARY_CONTENT, entry.getContent());
        trashValues.put(COLUMN_DIARY_DATE, entry.getDate());
        trashValues.put(COLUMN_TRASH_DELETED_AT, new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date()));
        db.insert(TABLE_TRASH_DIARY, null, trashValues);
        db.delete(TABLE_DIARY, COLUMN_DIARY_ID + " = ?", new String[]{String.valueOf(entry.getId())});
        db.close();
    }

    // --- Note Methods ---
    public void addNote(SortActivity.Note note, String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, userId);
        values.put(COLUMN_NOTE_TITLE, note.title);
        values.put(COLUMN_NOTE_CONTENT, note.content);
        long id = db.insert(TABLE_NOTES, null, values);
        note.id = id; // Set the ID back on the object
        db.close();
    }

    public List<SortActivity.Note> getAllNotes(String userId) {
        List<SortActivity.Note> noteList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, null, COLUMN_USER_ID + "=?", new String[]{userId}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_NOTE_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_TITLE));
                String content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_CONTENT));
                noteList.add(new SortActivity.Note(id, title, content));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return noteList;
    }

    public void updateNote(SortActivity.Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOTE_TITLE, note.title);
        values.put(COLUMN_NOTE_CONTENT, note.content);
        db.update(TABLE_NOTES, values, COLUMN_NOTE_ID + " = ?", new String[]{String.valueOf(note.id)});
        db.close();
    }

    public void deleteNoteAndMoveToTrash(SortActivity.Note note, String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues trashValues = new ContentValues();
        trashValues.put(COLUMN_USER_ID, userId);
        trashValues.put(COLUMN_TRASH_ORIG_ID, note.id);
        trashValues.put(COLUMN_NOTE_TITLE, note.title);
        trashValues.put(COLUMN_NOTE_CONTENT, note.content);
        trashValues.put(COLUMN_TRASH_DELETED_AT, new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date()));
        db.insert(TABLE_TRASH_NOTES, null, trashValues);
        db.delete(TABLE_NOTES, COLUMN_NOTE_ID + " = ?", new String[]{String.valueOf(note.id)});
        db.close();
    }

    // --- Trash Bin Methods ---
    public List<TrashItem> getTrashedNotes(String userId) {
        List<TrashItem> trashList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TRASH_NOTES, null, COLUMN_USER_ID + "=?", new String[]{userId}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_NOTE_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_TITLE));
                String content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_CONTENT));
                String deletedAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRASH_DELETED_AT));
                trashList.add(new TrashItem(id, title, content, "Deleted: " + deletedAt, TrashType.NOTE)); // Use enum
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return trashList;
    }

    public List<TrashItem> getTrashedTodos(String userId) {
        List<TrashItem> trashList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TRASH_TODOS, null, COLUMN_USER_ID + "=?", new String[]{userId}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TODO_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TODO_TITLE));
                String deletedAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRASH_DELETED_AT));
                trashList.add(new TrashItem(id, title, "To-Do Item", "Deleted: " + deletedAt, TrashType.TODO)); // Use enum
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return trashList;
    }

    public List<TrashItem> getTrashedDiary(String userId) {
        List<TrashItem> trashList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TRASH_DIARY, null, COLUMN_USER_ID + "=?", new String[]{userId}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_DIARY_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIARY_TITLE));
                String content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIARY_CONTENT));
                String deletedAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRASH_DELETED_AT));
                trashList.add(new TrashItem(id, title, content, "Deleted: " + deletedAt, TrashType.DIARY)); // Use enum
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return trashList;
    }

    // --- TRASH RESTORE METHODS ---
    public void restoreNote(long trashId, String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(TABLE_TRASH_NOTES, null, COLUMN_NOTE_ID + " = ?", new String[]{String.valueOf(trashId)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_ID, userId);
            values.put(COLUMN_NOTE_TITLE, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_TITLE)));
            values.put(COLUMN_NOTE_CONTENT, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_CONTENT)));
            db.insert(TABLE_NOTES, null, values);
            db.delete(TABLE_TRASH_NOTES, COLUMN_NOTE_ID + " = ?", new String[]{String.valueOf(trashId)});
        }
        if (cursor != null) cursor.close();
        db.close();
    }

    public void restoreTodo(long trashId, String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(TABLE_TRASH_TODOS, null, COLUMN_TODO_ID + " = ?", new String[]{String.valueOf(trashId)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_ID, userId);
            values.put(COLUMN_TODO_TITLE, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TODO_TITLE)));
            values.put(COLUMN_TODO_DONE, 0);
            db.insert(TABLE_TODOS, null, values);
            db.delete(TABLE_TRASH_TODOS, COLUMN_TODO_ID + " = ?", new String[]{String.valueOf(trashId)});
        }
        if (cursor != null) cursor.close();
        db.close();
    }

    public void restoreDiary(long trashId, String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(TABLE_TRASH_DIARY, null, COLUMN_DIARY_ID + " = ?", new String[]{String.valueOf(trashId)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_ID, userId);
            values.put(COLUMN_DIARY_TITLE, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIARY_TITLE)));
            values.put(COLUMN_DIARY_CONTENT, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIARY_CONTENT)));
            values.put(COLUMN_DIARY_DATE, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIARY_DATE)));
            db.insert(TABLE_DIARY, null, values);
            db.delete(TABLE_TRASH_DIARY, COLUMN_DIARY_ID + " = ?", new String[]{String.valueOf(trashId)});
        }
        if (cursor != null) cursor.close();
        db.close();
    }

    // --- TRASH PERMANENT DELETE METHODS ---
    public void deleteNoteFromTrash(long trashId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TRASH_NOTES, COLUMN_NOTE_ID + " = ?", new String[]{String.valueOf(trashId)});
        db.close();
    }

    public void deleteTodoFromTrash(long trashId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TRASH_TODOS, COLUMN_TODO_ID + " = ?", new String[]{String.valueOf(trashId)});
        db.close();
    }

    public void deleteDiaryFromTrash(long trashId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TRASH_DIARY, COLUMN_DIARY_ID + " = ?", new String[]{String.valueOf(trashId)});
        db.close();
    }

    // --- NEW: Settings Methods ---
    /**
     * Saves or replaces the settings for a user.
     * Uses "INSERT OR REPLACE" to handle both new and existing settings.
     */
    public void saveSettings(String userId, String mode, String color, String fontSize) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, userId);
        values.put(COLUMN_THEME_MODE, mode);
        values.put(COLUMN_THEME_COLOR, color);
        values.put(COLUMN_FONT_SIZE, fontSize);

        // "INSERT OR REPLACE" will insert if new, or replace if USER_ID already exists.
        db.insertWithOnConflict(TABLE_SETTINGS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    /**
     * Retrieves the settings for a user.
     * Returns null if no settings are found.
     */
    public Settings getSettings(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SETTINGS, null, COLUMN_USER_ID + "=?",
                new String[]{userId}, null, null, null);

        Settings settings = null;
        if (cursor != null && cursor.moveToFirst()) {
            String mode = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_THEME_MODE));
            String color = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_THEME_COLOR));
            String fontSize = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FONT_SIZE));
            settings = new Settings(mode, color, fontSize);
        }
        if (cursor != null) cursor.close();
        db.close();
        return settings;
    }
}

/**
 * Helper POJO (Plain Old Java Object) class to hold settings.
 * You can put this at the bottom of DBHelper.java or in its own file (Settings.java).
 */
class Settings {
    String themeMode;
    String themeColor;
    String fontSize;

    // Defaults
    public Settings() {
        this.themeMode = "light";
        this.themeColor = "purple";
        this.fontSize = "medium";
    }

    public Settings(String themeMode, String themeColor, String fontSize) {
        this.themeMode = themeMode;
        this.themeColor = themeColor;
        this.fontSize = fontSize;
    }

    // Getters
    public String getThemeMode() { return themeMode; }
    public String getThemeColor() { return themeColor; }
    public String getFontSize() { return fontSize; }
}
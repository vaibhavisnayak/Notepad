package com.example.notepad;

import java.util.ArrayList;
import java.util.List;

public class TodoRepository {
    private static final List<TodoItem> items = new ArrayList<>();

    public static List<TodoItem> getItems() {
        return items;
    }

    public static void addItem(TodoItem item) {
        items.add(item);
    }

    public static void updateItem(int index, TodoItem item) {
        if (index >= 0 && index < items.size()) items.set(index, item);
    }

    public static void removeItem(int index) {
        if (index >= 0 && index < items.size()) items.remove(index);
    }
}

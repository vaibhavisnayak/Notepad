package com.example.notepad;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {

    private final List<TodoItem> todoList;
    private final TodoItemListener listener;

    // We define the default font size here, to match your customizationActivity
    private static final float FONT_SIZE_MEDIUM_DEFAULT = 16f;

    public interface TodoItemListener {
        void onEdit(int position);
        void onDelete(int position);
        void onCheckboxToggled(int position, boolean isChecked);
    }

    public TodoAdapter(List<TodoItem> todoList, TodoItemListener listener) {
        this.todoList = todoList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_todo_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TodoItem item = todoList.get(position);

        // --- 3. THIS IS THE CORRECTED FONT LOGIC ---
        try {
            // Get the context
            Context context = holder.itemView.getContext();

            // Open the same SharedPreferences file
            SharedPreferences prefs = context.getSharedPreferences("Notepad2Prefs", Context.MODE_PRIVATE);

            // Read the saved "font_size" key
            // Use FONT_SIZE_MEDIUM_DEFAULT (16f) if no value is saved
            float fontSize = prefs.getFloat("font_size", FONT_SIZE_MEDIUM_DEFAULT);

            // Apply it to the CheckBox text
            holder.checkBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSize);

        } catch (Exception e) {
            // Failsafe
        }
        // --- END OF FONT FIX ---

        // Bind data
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setText(item.getTitle());
        holder.checkBox.setChecked(item.isCompleted());

        // Set listeners
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) listener.onCheckboxToggled(holder.getAdapterPosition(), isChecked);
        });

        holder.editButton.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(holder.getAdapterPosition());
        });

        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return todoList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        ImageView editButton;
        ImageView deleteButton;

        ViewHolder(View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.cb_title);
            editButton = itemView.findViewById(R.id.iv_edit);
            deleteButton = itemView.findViewById(R.id.iv_delete);
        }
    }
}
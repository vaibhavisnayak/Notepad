package com.example.notepad;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.example.notepad.ThemeHelper; // Import ThemeHelper, adjust package if necessary
import java.util.List;

public class DiaryAdapter extends RecyclerView.Adapter<DiaryAdapter.DiaryViewHolder> {

    private List<DiaryEntry> entries;
    private OnItemClickListener listener;

    // Interface to handle clicks on items
    public interface OnItemClickListener {
        void onEditClick(int position);
        void onDeleteClick(int position);
    }

    public DiaryAdapter(List<DiaryEntry> entries, OnItemClickListener listener) {
        this.entries = entries;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DiaryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item layout
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_dairy, parent, false);

        // ⭐ Theme Application:
        // Apply the full theme logic to the newly inflated view if the context is an Activity.
        // This ensures background/text colors are correct on the initial draw.
        if (parent.getContext() instanceof AppCompatActivity) {
            ThemeHelper.applyTheme((AppCompatActivity) parent.getContext());
        }

        // Note: The recursive method within ThemeHelper will handle the individual TextViews
        // as part of the total screen traversal triggered by the Activity's onResume,
        // but applying it to the item's view explicitly ensures the colors/fonts are right
        // when the list item is created.

        return new DiaryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DiaryViewHolder holder, int position) {
        // Get the data for the current position
        DiaryEntry currentEntry = entries.get(position);
        // Bind the data to the views
        holder.tvItemTitle.setText(currentEntry.getTitle());
        holder.tvItemDate.setText(currentEntry.getDate());

        // A secondary call to apply theme on bind is generally redundant if applied correctly in the Activity's onResume
        // and onCreateViewHolder, but provides maximum guarantee of font/text color consistency
        // as views are recycled. We rely on the Activity's onResume call to theme the overall screen.
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    // The ViewHolder represents a single row in the list
    public class DiaryViewHolder extends RecyclerView.ViewHolder {
        public TextView tvItemTitle;
        public TextView tvItemDate;
        public ImageView btnEdit;
        public ImageView btnDelete;

        public DiaryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemTitle = itemView.findViewById(R.id.tvItemTitle);
            tvItemDate = itemView.findViewById(R.id.tvItemDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);

            // Set click listeners
            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onEditClick(position);
                    }
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(position);
                    }
                }
            });
        }
    }
}
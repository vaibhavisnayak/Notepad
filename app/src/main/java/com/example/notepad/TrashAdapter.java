package com.example.notepad;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.notepad.TrashItem;
import com.example.notepad.R;

import java.util.List;

public class TrashAdapter extends RecyclerView.Adapter<TrashAdapter.TrashViewHolder> {

    private List<TrashItem> trashItemList;
    private final OnItemActionClickListener listener;

    public interface OnItemActionClickListener {
        void onRestoreClick(int position);
        void onDeleteClick(int position);
    }

    public TrashAdapter(List<TrashItem> trashItemList, OnItemActionClickListener listener) {
        this.trashItemList = trashItemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TrashViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_trash, parent, false);
        return new TrashViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TrashViewHolder holder, int position) {
        TrashItem currentItem = trashItemList.get(position);
        holder.title.setText(currentItem.getTitle());
        holder.description.setText(currentItem.getDescription());
        holder.deletedDate.setText(currentItem.getDeletedDate());

        holder.restoreButton.setOnClickListener(v -> listener.onRestoreClick(position));
        holder.deleteButton.setOnClickListener(v -> listener.onDeleteClick(position));
    }

    @Override
    public int getItemCount() {
        return trashItemList.size();
    }

    // Method to update the list data
    public void updateData(List<TrashItem> newTrashItemList) {
        this.trashItemList = newTrashItemList;
        notifyDataSetChanged();
    }

    static class TrashViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView description;
        TextView deletedDate;
        ImageView restoreButton;
        ImageView deleteButton;

        public TrashViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.itemTitle);
            description = itemView.findViewById(R.id.itemDescription);
            deletedDate = itemView.findViewById(R.id.itemDeletedDate);
            restoreButton = itemView.findViewById(R.id.restoreButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
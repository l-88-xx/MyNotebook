package com.example.mynotebook;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {
    private final OnNoteListener listener;
    private List<Note> notes;
    public NoteAdapter(List<Note> notes, OnNoteListener listener) {
        this.notes = notes;
        this.listener = listener;
    }
    public void setNotes(List<Note> notes) {
        this.notes = notes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {

        Note note = notes.get(position);
        holder.tvNumber.setText((position + 1) + ".");
        holder.tvTitle.setText(note.getTitle());
        holder.tvContent.setText(note.getContent());

        if(note.isPinned()){
            holder.ivPinned.setVisibility(View.VISIBLE);
        }else{
            holder.ivPinned.setVisibility(View.GONE);
        }

        holder.ivMenu.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(v.getContext(), holder.ivMenu);

            popupMenu.inflate(R.menu.note_menu);

            popupMenu.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_edit) {
                    listener.onEdit(note);
                    return true;
                }
                if (item.getItemId() == R.id.action_pin) {
                    listener.onPin(note);
                    return true;
                }
                return false;
            });
            popupMenu.getMenu().findItem(R.id.action_pin)
                    .setTitle(note.isPinned() ? "Odepnij" : "Przypnij");
            popupMenu.show();
        });
        holder.ivDelete.setOnClickListener(v -> listener.onDelete(note));
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    public interface OnNoteListener {
        void onEdit(Note note);
        void onDelete(Note note);
        void onPin(Note note);
    }
    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvContent;
        TextView tvNumber;
        ImageView ivMenu;
        ImageView ivDelete;
        ImageView ivPinned;
        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvContent = itemView.findViewById(R.id.tvContent);
            ivMenu = itemView.findViewById(R.id.ivMenu);
            ivDelete = itemView.findViewById(R.id.ivDelete);
            tvNumber = itemView.findViewById(R.id.tvNumber);
            ivPinned = itemView.findViewById(R.id.ivPinned);
        }
    }
}

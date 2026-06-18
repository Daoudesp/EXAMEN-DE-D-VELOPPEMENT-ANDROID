package com.example.projet_devmobile.adapter;

import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projet_devmobile.R;
import com.example.projet_devmobile.model.Note;
import com.example.projet_devmobile.util.NoteUtils;

import java.util.ArrayList;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    public interface NoteInteractionListener {
        void onNoteClick(Note note);

        void onNoteDoubleClick(Note note);
    }

    private final List<Note> notes = new ArrayList<>();
    private final NoteInteractionListener listener;
    private long lastClickTime;
    private long lastClickedNoteId = -1;

    public NoteAdapter(NoteInteractionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Note> newNotes) {
        notes.clear();
        notes.addAll(newNotes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notes.get(position);
        holder.bind(note, position);
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    class NoteViewHolder extends RecyclerView.ViewHolder {

        private final TextView titleText;
        private final TextView dateText;
        private final ImageView favoriteIcon;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.noteTitleText);
            dateText = itemView.findViewById(R.id.noteDateText);
            favoriteIcon = itemView.findViewById(R.id.favoriteIcon);
        }

        void bind(Note note, int position) {
            titleText.setText(note.getTitle());
            dateText.setText(NoteUtils.formatDate(note.getCreatedAt()));

            // Appliquer la couleur sur tout le fond en conservant les coins arrondis
            float cornerRadius = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 12, itemView.getResources().getDisplayMetrics());
            int strokeWidth = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 1, itemView.getResources().getDisplayMetrics());
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(cornerRadius);
            bg.setColor(NoteUtils.parseColor(note.getColorHex()));
            bg.setStroke(strokeWidth, 0x1A000000);
            itemView.setBackground(bg);
            favoriteIcon.setImageResource(note.isFavorite()
                    ? R.drawable.ic_star_filled
                    : R.drawable.ic_star_outline);

            itemView.setOnClickListener(v -> {
                long now = System.currentTimeMillis();
                if (note.getId() == lastClickedNoteId && now - lastClickTime < 300) {
                    listener.onNoteDoubleClick(note);
                    lastClickTime = 0;
                    lastClickedNoteId = -1;
                } else {
                    lastClickTime = now;
                    lastClickedNoteId = note.getId();
                    itemView.postDelayed(() -> {
                        if (lastClickedNoteId == note.getId() && lastClickTime != 0) {
                            listener.onNoteClick(note);
                            lastClickTime = 0;
                            lastClickedNoteId = -1;
                        }
                    }, 300);
                }
            });
        }
    }
}

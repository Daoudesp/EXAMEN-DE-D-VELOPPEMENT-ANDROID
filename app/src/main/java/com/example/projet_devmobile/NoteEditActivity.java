package com.example.projet_devmobile;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.projet_devmobile.model.Note;
import com.example.projet_devmobile.repository.NoteRepository;
import com.example.projet_devmobile.util.NoteUtils;
import com.google.android.material.button.MaterialButton;

public class NoteEditActivity extends AppCompatActivity {

    private NoteRepository noteRepository;

    private LinearLayout noteCardView;
    private EditText titleEditText;
    private EditText contentEditText;
    private LinearLayout secondaryActions;
    private ImageButton deleteButton;
    private ImageButton shareButton;
    private MaterialButton saveButton;

    private long noteId = -1;
    private String selectedColorHex;
    private Note existingNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_note_edit);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.editRoot), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        noteRepository = new NoteRepository(this);

        noteCardView = findViewById(R.id.noteCardView);
        titleEditText = findViewById(R.id.titleEditText);
        contentEditText = findViewById(R.id.contentEditText);
        secondaryActions = findViewById(R.id.secondaryActions);
        deleteButton = findViewById(R.id.deleteButton);
        shareButton = findViewById(R.id.shareButton);
        saveButton = findViewById(R.id.saveButton);

        noteId = getIntent().getLongExtra(MainActivity.EXTRA_NOTE_ID, -1);
        selectedColorHex = getIntent().getStringExtra(MainActivity.EXTRA_SELECTED_COLOR);
        if (selectedColorHex == null) {
            selectedColorHex = NoteUtils.NOTE_COLORS[5];
        }

        if (noteId != -1) {
            existingNote = noteRepository.getNoteById(noteId);
            if (existingNote != null) {
                populateExistingNote();
            } else {
                noteId = -1;
            }
        }

        applyCardColor();
        setupActions();
    }

    private void populateExistingNote() {
        titleEditText.setText(existingNote.getTitle());
        contentEditText.setText(existingNote.getContent());
        selectedColorHex = existingNote.getColorHex();
        secondaryActions.setVisibility(View.VISIBLE);
        saveButton.setText(R.string.modify_note);
    }

    private void applyCardColor() {
        float cornerRadius = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics());
        int strokeWidth = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 1, getResources().getDisplayMetrics());
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(cornerRadius);
        bg.setColor(NoteUtils.parseColor(selectedColorHex));
        bg.setStroke(strokeWidth, 0x1A000000);
        noteCardView.setBackground(bg);
    }

    private void setupActions() {
        saveButton.setOnClickListener(v -> saveNote());
        deleteButton.setOnClickListener(v -> confirmDelete());
        shareButton.setOnClickListener(v -> shareNote());
    }

    private void saveNote() {
        String title = titleEditText.getText().toString().trim();
        String content = contentEditText.getText().toString().trim();

        Note note = new Note();
        note.setTitle(title);
        note.setContent(content);
        note.setColorHex(selectedColorHex);

        if (note.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_note, Toast.LENGTH_SHORT).show();
            return;
        }

        if (existingNote != null) {
            note.setId(existingNote.getId());
            note.setCreatedAt(existingNote.getCreatedAt());
            note.setFavorite(existingNote.isFavorite());
        } else {
            note.setId(noteRepository.generateId());
            note.setCreatedAt(System.currentTimeMillis());
            note.setFavorite(false);
        }

        noteRepository.upsertNote(note);
        Toast.makeText(this, R.string.note_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete)
                .setMessage(existingNote.getTitle())
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    noteRepository.deleteNote(existingNote.getId());
                    Toast.makeText(this, R.string.note_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void shareNote() {
        String title = titleEditText.getText().toString().trim();
        String content = contentEditText.getText().toString().trim();

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_note_subject, title));
        shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_note_body, title, content));
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_note_title)));
    }
}

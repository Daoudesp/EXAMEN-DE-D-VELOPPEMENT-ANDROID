package com.example.projet_devmobile;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projet_devmobile.adapter.NoteAdapter;
import com.example.projet_devmobile.model.Note;
import com.example.projet_devmobile.repository.NoteRepository;
import com.example.projet_devmobile.util.NoteUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements NoteAdapter.NoteInteractionListener {

    public static final String EXTRA_NOTE_ID = "extra_note_id";
    public static final String EXTRA_SELECTED_COLOR = "extra_selected_color";

    private enum SortMode {
        DATE_DESC,
        TITLE_ASC
    }

    private NoteRepository noteRepository;
    private NoteAdapter noteAdapter;
    private List<Note> allNotes = new ArrayList<>();

    private EditText searchEditText;
    private TextView emptyText;
    private TextView noteCounterText;
    private TextView favoritesButton;
    private LinearLayout colorPalette;
    private View colorPaletteScroll;

    private boolean favoritesFilterActive;
    private SortMode sortMode = SortMode.DATE_DESC;
    private String pendingSelectedColor = NoteUtils.NOTE_COLORS[5];

    private final ActivityResultLauncher<Intent> editNoteLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    new ActivityResultCallback<ActivityResult>() {
                        @Override
                        public void onActivityResult(ActivityResult result) {
                            refreshNotes();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        noteRepository = new NoteRepository(this);

        searchEditText = findViewById(R.id.searchEditText);
        emptyText = findViewById(R.id.emptyText);
        noteCounterText = findViewById(R.id.noteCounterText);
        favoritesButton = findViewById(R.id.favoritesButton);
        colorPalette = findViewById(R.id.colorPalette);
        colorPaletteScroll = findViewById(R.id.colorPaletteScroll);
        FloatingActionButton addFab = findViewById(R.id.addFab);
        RecyclerView notesRecyclerView = findViewById(R.id.notesRecyclerView);
        View sortButton = findViewById(R.id.sortButton);

        noteAdapter = new NoteAdapter(this);
        notesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        notesRecyclerView.setAdapter(noteAdapter);

        setupColorPalette();
        setupListeners(addFab, sortButton);
        refreshNotes();
    }

    private void setupColorPalette() {
        NoteUtils.populateColorPalette(this, colorPalette, pendingSelectedColor, colorHex -> {
            pendingSelectedColor = colorHex;
            hideColorPalette();
            openNoteEditor(-1, colorHex);
        });
    }

    private void setupListeners(FloatingActionButton addFab, View sortButton) {
        addFab.setOnClickListener(v -> toggleColorPalette());

        favoritesButton.setOnClickListener(v -> {
            favoritesFilterActive = !favoritesFilterActive;
            updateFavoritesButton();
            applyFilters();
        });

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        sortButton.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(this, v);
            popupMenu.getMenuInflater().inflate(R.menu.menu_main, popupMenu.getMenu());
            popupMenu.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.action_sort_date) {
                    sortMode = SortMode.DATE_DESC;
                } else if (itemId == R.id.action_sort_title) {
                    sortMode = SortMode.TITLE_ASC;
                }
                applyFilters();
                return true;
            });
            popupMenu.show();
        });
    }

    private void toggleColorPalette() {
        if (colorPaletteScroll.getVisibility() == View.VISIBLE) {
            hideColorPalette();
        } else {
            showColorPalette();
        }
    }

    private void showColorPalette() {
        NoteUtils.populateColorPalette(this, colorPalette, pendingSelectedColor, colorHex -> {
            pendingSelectedColor = colorHex;
            hideColorPalette();
            openNoteEditor(-1, colorHex);
        });
        colorPaletteScroll.setVisibility(View.VISIBLE);
    }

    private void hideColorPalette() {
        colorPaletteScroll.setVisibility(View.GONE);
    }

    private void refreshNotes() {
        allNotes = noteRepository.loadNotes();
        applyFilters();
    }

    private void applyFilters() {
        List<Note> filteredNotes = new ArrayList<>();

        String query = searchEditText.getText().toString().trim().toLowerCase(Locale.getDefault());

        for (Note note : allNotes) {
            if (favoritesFilterActive && !note.isFavorite()) {
                continue;
            }

            if (!query.isEmpty() && !note.getTitle().toLowerCase(Locale.getDefault()).contains(query)) {
                continue;
            }

            filteredNotes.add(note);
        }

        sortNotes(filteredNotes);
        noteAdapter.submitList(filteredNotes);
        updateUiState(filteredNotes);
    }

    private void sortNotes(List<Note> notes) {
        if (sortMode == SortMode.TITLE_ASC) {
            Collections.sort(notes, Comparator.comparing(note -> note.getTitle().toLowerCase(Locale.getDefault())));
        } else {
            Collections.sort(notes, (first, second) -> Long.compare(second.getCreatedAt(), first.getCreatedAt()));
        }
    }

    private void updateUiState(List<Note> visibleNotes) {
        noteCounterText.setText(getString(R.string.note_counter, allNotes.size()));
        emptyText.setVisibility(visibleNotes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void updateFavoritesButton() {
        favoritesButton.setText(favoritesFilterActive ? R.string.favorites_active : R.string.favorites);
        favoritesButton.setBackgroundResource(favoritesFilterActive
                ? R.drawable.bg_favorites_button_active
                : R.drawable.bg_favorites_button);
        favoritesButton.setTextColor(getResources().getColor(
                favoritesFilterActive ? R.color.white : R.color.blue, getTheme()));
    }

    private void openNoteEditor(long noteId, String colorHex) {
        Intent intent = new Intent(this, NoteEditActivity.class);
        if (noteId != -1) {
            intent.putExtra(EXTRA_NOTE_ID, noteId);
        }
        intent.putExtra(EXTRA_SELECTED_COLOR, colorHex);
        editNoteLauncher.launch(intent);
    }

    @Override
    public void onNoteClick(Note note) {
        openNoteEditor(note.getId(), note.getColorHex());
    }

    @Override
    public void onNoteDoubleClick(Note note) {
        note.setFavorite(!note.isFavorite());
        noteRepository.upsertNote(note);
        refreshNotes();
        Toast.makeText(this,
                note.isFavorite() ? R.string.favorite_added : R.string.favorite_removed,
                Toast.LENGTH_SHORT).show();
    }
}

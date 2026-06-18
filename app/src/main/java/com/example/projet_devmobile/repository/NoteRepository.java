package com.example.projet_devmobile.repository;

import android.content.Context;

import com.example.projet_devmobile.model.Note;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class NoteRepository {

    private static final String NOTES_FILE = "notes.json";

    private final File notesFile;
    private final Gson gson;

    public NoteRepository(Context context) {
        notesFile = new File(context.getFilesDir(), NOTES_FILE);
        gson = new Gson();
    }

    public synchronized List<Note> loadNotes() {
        if (!notesFile.exists()) {
            return new ArrayList<>();
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(notesFile))) {
            Type listType = new TypeToken<ArrayList<Note>>() {
            }.getType();
            List<Note> notes = gson.fromJson(reader, listType);
            return notes != null ? notes : new ArrayList<>();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public synchronized void saveNotes(List<Note> notes) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(notesFile, false))) {
            gson.toJson(notes, writer);
        } catch (IOException ignored) {
        }
    }

    public synchronized Note getNoteById(long id) {
        for (Note note : loadNotes()) {
            if (note.getId() == id) {
                return note;
            }
        }
        return null;
    }

    public synchronized void upsertNote(Note note) {
        List<Note> notes = loadNotes();
        boolean updated = false;

        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId() == note.getId()) {
                notes.set(i, note);
                updated = true;
                break;
            }
        }

        if (!updated) {
            notes.add(note);
        }

        saveNotes(notes);
    }

    public synchronized void deleteNote(long id) {
        List<Note> notes = loadNotes();
        notes.removeIf(note -> note.getId() == id);
        saveNotes(notes);
    }

    public synchronized long generateId() {
        long maxId = 0;
        for (Note note : loadNotes()) {
            maxId = Math.max(maxId, note.getId());
        }
        return maxId + 1;
    }
}

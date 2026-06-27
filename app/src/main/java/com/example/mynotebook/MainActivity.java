package com.example.mynotebook;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private FloatingActionButton btnAdd;
    private NoteAdapter adapter;
    private AppDatabase database;
    private NoteDao noteDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        btnAdd = findViewById(R.id.btnAdd);
        database = AppDatabase.getInstance(this);
        noteDao = database.noteDao();

        adapter = new NoteAdapter(new ArrayList<>(), new NoteAdapter.OnNoteListener() {

            @Override
            public void onEdit(Note note) {
                showEditDialog(note);
            }
            @Override
            public void onDelete(Note note) {
                deleteNote(note);
            }
            @Override
            public void onPin(Note note) {

                note.setPinned(!note.isPinned());
                new Thread(() -> {
                    noteDao.update(note);
                    runOnUiThread(() -> loadNotes());
                }).start();
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        btnAdd.setOnClickListener(v -> showAddDialog());

        loadNotes();
    }

    private void loadNotes() {

        new Thread(() -> {
            List<Note> notes = noteDao.getAllNotes();
            runOnUiThread(() -> adapter.setNotes(notes));
        }).start();
    }

    private void showAddDialog() {

        View view = getLayoutInflater().inflate(R.layout.dialog_add_edit, null);

        EditText etTitle = view.findViewById(R.id.etTitle);
        EditText etContent = view.findViewById(R.id.etContent);

        new AlertDialog.Builder(this)
                .setTitle("Nowa notatka")
                .setView(view)
                .setPositiveButton("Zapisz", (dialog, which) -> {

                    String title = etTitle.getText().toString().trim();
                    String content = etContent.getText().toString().trim();

                    if (title.isEmpty() && content.isEmpty()) {
                        return;
                    }

                    new Thread(() -> {
                        noteDao.insert(new Note(title, content));
                        runOnUiThread(this::loadNotes);}).start();
                })
                .setNegativeButton("Anuluj", null)
                .show();
    }
    private void showEditDialog(Note note) {

        View view = getLayoutInflater().inflate(R.layout.dialog_add_edit, null);

        EditText etTitle = view.findViewById(R.id.etTitle);
        EditText etContent = view.findViewById(R.id.etContent);

        etTitle.setText(note.getTitle());
        etContent.setText(note.getContent());

        new AlertDialog.Builder(this)
                .setTitle("Edytuj notatkę")
                .setView(view)
                .setPositiveButton("Zapisz", (dialog, which) -> {

                    String title = etTitle.getText().toString().trim();
                    String content = etContent.getText().toString().trim();

                    Note updated = new Note(
                            note.getId(),
                            title,
                            content,
                            note.isPinned());
                    new Thread(() -> {
                        noteDao.update(updated);
                        runOnUiThread(this::loadNotes);
                    }).start();
                })
                .setNegativeButton("Anuluj", null)
                .show();
    }
    private void deleteNote(Note note) {

        new AlertDialog.Builder(this)
                .setTitle("Usuń notatkę")
                .setMessage("Czy na pewno chcesz usunąć notatkę?")
                .setPositiveButton("Usuń", (dialog, which) -> {

                    new Thread(() -> {
                        noteDao.delete(note);
                        runOnUiThread(this::loadNotes);
                    }).start();})
                .setNegativeButton("Anuluj", null)
                .show();
    }
}
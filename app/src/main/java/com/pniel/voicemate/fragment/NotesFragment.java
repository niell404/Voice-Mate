package com.pniel.voicemate.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.pniel.voicemate.R;
import com.pniel.voicemate.adapter.NoteAdapter;
import com.pniel.voicemate.database.DatabaseClient;
import com.pniel.voicemate.entity.Note;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotesFragment extends Fragment {

    private RecyclerView rvNotes;
    private FloatingActionButton fabAddNote;
    private NoteAdapter adapter;

    public NotesFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_notes, container, false);

        rvNotes = view.findViewById(R.id.rvNotes);
        fabAddNote = view.findViewById(R.id.fabAddNote);

        adapter = new NoteAdapter();

        rvNotes.setLayoutManager(new LinearLayoutManager(getContext()));
        rvNotes.setAdapter(adapter);

        DatabaseClient.getInstance(requireContext())
                .getDatabase()
                .noteDao()
                .getAllNotes()
                .observe(getViewLifecycleOwner(), new Observer<List<Note>>() {
                    @Override
                    public void onChanged(List<Note> notes) {
                        adapter.setNotes(notes);
                    }
                });

        fabAddNote.setOnClickListener(v -> showAddDialog());

        adapter.setOnItemClickListener(note -> showOptionDialog(note));

        return view;
    }

    private void showAddDialog() {

        View dialogView = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_add_note, null);

        EditText edtTitle = dialogView.findViewById(R.id.edtTitle);
        EditText edtContent = dialogView.findViewById(R.id.edtContent);

        new AlertDialog.Builder(getContext())
                .setTitle("Tambah Catatan")
                .setView(dialogView)
                .setPositiveButton("Simpan", (dialog, which) -> {

                    String title = edtTitle.getText().toString().trim();
                    String content = edtContent.getText().toString().trim();

                    if (TextUtils.isEmpty(title))
                        return;

                    String date = new SimpleDateFormat(
                            "dd MMM yyyy HH:mm",
                            Locale.getDefault())
                            .format(new Date());

                    Note note = new Note(title, content, date);

                    new Thread(() -> {

                        DatabaseClient.getInstance(requireContext())
                                .getDatabase()
                                .noteDao()
                                .insert(note);

                        if (isAdded()) {

                            requireActivity().runOnUiThread(() ->

                                    android.widget.Toast.makeText(
                                            requireContext(),
                                            "Catatan berhasil disimpan",
                                            android.widget.Toast.LENGTH_SHORT
                                    ).show()

                            );

                        }

                    }).start();

                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showOptionDialog(Note note) {

        String[] menu = {
                "Edit",
                "Hapus"
        };

        new AlertDialog.Builder(getContext())
                .setTitle(note.getTitle())
                .setItems(menu, (dialog, which) -> {

                    if (which == 0) {

                        showEditDialog(note);

                    } else {

                        new AlertDialog.Builder(getContext())
                                .setTitle("Hapus Catatan")
                                .setMessage("Yakin ingin menghapus catatan ini?")
                                .setPositiveButton("Hapus", (d, w) -> {

                                    new Thread(() -> {

                                        DatabaseClient.getInstance(requireContext())
                                                .getDatabase()
                                                .noteDao()
                                                .delete(note);

                                    }).start();

                                })
                                .setNegativeButton("Batal", null)
                                .show();

                    }

                })
                .show();

    }

    private void showEditDialog(Note note) {

        View dialogView = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_add_note, null);

        EditText edtTitle = dialogView.findViewById(R.id.edtTitle);
        EditText edtContent = dialogView.findViewById(R.id.edtContent);

        edtTitle.setText(note.getTitle());
        edtContent.setText(note.getContent());

        new AlertDialog.Builder(getContext())
                .setTitle("Edit Catatan")
                .setView(dialogView)
                .setPositiveButton("Update", (dialog, which) -> {

                    String title = edtTitle.getText().toString().trim();
                    String content = edtContent.getText().toString().trim();

                    if (TextUtils.isEmpty(title))
                        return;

                    note.setTitle(title);
                    note.setContent(content);

                    new Thread(() -> {

                        DatabaseClient.getInstance(requireContext())
                                .getDatabase()
                                .noteDao()
                                .update(note);

                    }).start();

                })
                .setNegativeButton("Batal", null)
                .show();

    }

}
package com.pniel.voicemate.fragment;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.pniel.voicemate.manager.TTSManager;

import com.pniel.voicemate.voice.VoiceAction;
import com.pniel.voicemate.voice.VoiceParser;
import com.pniel.voicemate.voice.VoiceResult;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;

import com.pniel.voicemate.R;
import com.pniel.voicemate.database.DatabaseClient;
import com.pniel.voicemate.entity.Note;
import com.pniel.voicemate.entity.Schedule;

import java.util.ArrayList;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private ImageView btnMic;
    private TextView txtStatus;
    private TextView txtSchedule;
    private TextView txtNotes;
    private TTSManager ttsManager;

    private boolean containsAny(String text, String... words) {

        for (String word : words) {

            if (text.contains(word)) {
                return true;
            }

        }

        return false;

    }

    private boolean isScheduleCommand(String text){

        return containsAny(
                text,

                "jadwal",
                "jadwalkan",
                "ingatkan",
                "reminder",

                "besok",
                "lusa",
                "senin",
                "selasa",
                "rabu",
                "kamis",
                "jumat",
                "sabtu",
                "minggu",

                "jam",
                "pukul",

                "hari ini",
                "malam",
                "pagi",
                "siang",
                "sore");
    }
    private final ActivityResultLauncher<Intent> speechLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode() == Activity.RESULT_OK &&
                                result.getData() != null) {

                            ArrayList<String> results =
                                    result.getData().getStringArrayListExtra(
                                            RecognizerIntent.EXTRA_RESULTS);

                            if (results != null && !results.isEmpty()) {
                                processVoiceCommand(results.get(0));
                            }
                        }
                    });

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {

                        if (granted) {
                            startSpeech();
                        } else {
                            txtStatus.setText("Microphone permission denied");
                            ttsManager.speak("Microphone permission denied");
                        }

                    });
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_home,
                container,
                false);

        btnMic = view.findViewById(R.id.btnMic);
        txtStatus = view.findViewById(R.id.txtStatus);
        txtSchedule = view.findViewById(R.id.txtSchedule);
        txtNotes = view.findViewById(R.id.txtNotes);
        ttsManager = new TTSManager(requireContext());

        btnMic.setOnClickListener(v -> {

            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {

                startSpeech();

            } else {

                permissionLauncher.launch(
                        Manifest.permission.RECORD_AUDIO);

            }

        });

        DatabaseClient.getInstance(requireContext())
                .getDatabase()
                .scheduleDao()
                .getLatestSchedule()
                .observe(getViewLifecycleOwner(), new Observer<Schedule>() {
                    @Override
                    public void onChanged(Schedule schedule) {

                        if (schedule == null) {

                            txtSchedule.setText("No schedule today");

                        } else {

                            txtSchedule.setText(
                                    "📅 " + schedule.getTitle()
                                            + "\n🕒 "
                                            + schedule.getDate()
                                            + " • "
                                            + schedule.getTime());

                        }

                    }
                });

        DatabaseClient.getInstance(requireContext())
                .getDatabase()
                .noteDao()
                .getAllNotes()
                .observe(getViewLifecycleOwner(), new Observer<java.util.List<Note>>() {
                    @Override
                    public void onChanged(java.util.List<Note> notes) {

                        if (notes == null || notes.isEmpty()) {

                            txtNotes.setText("No notes yet");

                        } else {

                            Note note = notes.get(0);

                            txtNotes.setText(
                                    "📝 " + note.getTitle()
                                            + "\n"
                                            + note.getContent());

                        }

                    }
                });

        return view;
    }

    private void startSpeech() {

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault());

        intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Speak now...");

        try {

            speechLauncher.launch(intent);

        } catch (Exception e) {

            txtStatus.setText("Speech Recognition tidak tersedia");
            ttsManager.speak("Speech Recognition tidak tersedia");

        }

    }
    private void saveVoiceNote(String text) {

        if (text == null || text.trim().isEmpty()) {

            txtStatus.setText("Isi catatan kosong");
            ttsManager.speak("Isi catatan kosong");
            return;

        }

        String isi = text.trim();

        String tanggal = new java.text.SimpleDateFormat(
                "dd MMM yyyy HH:mm",
                java.util.Locale.getDefault())
                .format(new java.util.Date());

        Note note = new Note(
                "Catatan Suara",
                isi,
                tanggal);

        final android.content.Context context = requireContext();

        new Thread(() -> {

            DatabaseClient.getInstance(context)
                    .getDatabase()
                    .noteDao()
                    .insert(note);

            requireActivity().runOnUiThread(() -> {

                txtStatus.setText("Catatan berhasil disimpan");

                ttsManager.speak("Catatan berhasil disimpan");

            });

        }).start();

    }
    private void processVoiceCommand(String command) {

        VoiceResult result = VoiceParser.parse(command);

        String reply = "";
        // =======================
// VOICE NOTE
// =======================

        if (result.getAction() == VoiceAction.NOTE) {

            saveVoiceNote(result.getData());
            return;

        }

        if (command.contains("halo")) {

            reply = "Halo, ada yang bisa saya bantu?";

        }else if(result.getAction()==VoiceAction.TIME){

            java.text.SimpleDateFormat sdf =
                    new java.text.SimpleDateFormat(
                            "HH:mm",
                            java.util.Locale.getDefault());

            reply = "Sekarang pukul " + sdf.format(new java.util.Date());

        }else if(result.getAction()==VoiceAction.DATE){

            java.text.SimpleDateFormat sdf =
                    new java.text.SimpleDateFormat(
                            "dd MMMM yyyy",
                            new java.util.Locale("id", "ID"));

            reply = "Hari ini " + sdf.format(new java.util.Date());

        }else if(result.getAction()==VoiceAction.OPEN_NOTE){

            reply="Membuka menu catatan";

            ((com.pniel.voicemate.activity.MainActivity)requireActivity())
                    .openNotes();


        }else if(result.getAction()==VoiceAction.OPEN_SCHEDULE){

            reply = "Membuka menu jadwal";

            ((com.pniel.voicemate.activity.MainActivity) requireActivity())
                    .openSchedule();

        }else if(result.getAction()==VoiceAction.OPEN_PROFILE){

            reply = "Membuka profil";

            ((com.pniel.voicemate.activity.MainActivity) requireActivity())
                    .openProfile();

        } else if (command.contains("home")) {

            reply = "Kembali ke beranda";

            requireActivity().onBackPressed();

        } else if (command.contains("jadwal")) {

            reply = txtSchedule.getText().toString();

        } else if (command.contains("catatan")) {

            reply = txtNotes.getText().toString();

        } else {

            reply = "Saya mendengar " + command;

        }

        txtStatus.setText(reply);
        ttsManager.speak(reply);

    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (ttsManager != null) {
            ttsManager.stop();
        }
    }
}
package com.pniel.voicemate.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import com.pniel.voicemate.manager.ReminderManager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.pniel.voicemate.R;
import com.pniel.voicemate.adapter.ScheduleAdapter;
import com.pniel.voicemate.database.DatabaseClient;
import com.pniel.voicemate.entity.Schedule;

import java.util.List;

public class ScheduleFragment extends Fragment {

    private RecyclerView rvSchedule;
    private FloatingActionButton fabAddSchedule;
    private ScheduleAdapter adapter;

    public ScheduleFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_schedule, container, false);

        rvSchedule = view.findViewById(R.id.rvSchedule);
        fabAddSchedule = view.findViewById(R.id.fabAddSchedule);

        adapter = new ScheduleAdapter();

        rvSchedule.setLayoutManager(new LinearLayoutManager(getContext()));
        rvSchedule.setAdapter(adapter);

        DatabaseClient.getInstance(requireContext())
                .getDatabase()
                .scheduleDao()
                .getAllSchedule()
                .observe(getViewLifecycleOwner(), new Observer<List<Schedule>>() {
                    @Override
                    public void onChanged(List<Schedule> schedules) {
                        adapter.setSchedules(schedules);
                    }
                });

        fabAddSchedule.setOnClickListener(v -> showAddDialog());

        adapter.setOnItemClickListener(schedule -> showOptionDialog(schedule));

        return view;
    }

    private void showAddDialog() {

        View dialogView = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_add_schedule, null);

        EditText edtTitle = dialogView.findViewById(R.id.edtTitle);
        EditText edtDate = dialogView.findViewById(R.id.edtDate);
        EditText edtTime = dialogView.findViewById(R.id.edtTime);

        Calendar calendar = Calendar.getInstance();

        edtDate.setOnClickListener(v -> {

            DatePickerDialog picker = new DatePickerDialog(
                    requireContext(),
                    (view, year, month, dayOfMonth) -> {

                        calendar.set(year, month, dayOfMonth);

                        SimpleDateFormat sdf =
                                new SimpleDateFormat(
                                        "dd MMMM yyyy",
                                        new Locale("id", "ID"));

                        edtDate.setText(sdf.format(calendar.getTime()));

                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));

            picker.show();

        });

        edtTime.setOnClickListener(v -> {

            TimePickerDialog picker = new TimePickerDialog(
                    requireContext(),
                    (view, hour, minute) -> {

                        edtTime.setText(
                                String.format(
                                        Locale.getDefault(),
                                        "%02d:%02d",
                                        hour,
                                        minute));

                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true);

            picker.show();

        });

        new AlertDialog.Builder(getContext())
                .setTitle("Tambah Jadwal")
                .setView(dialogView)
                .setPositiveButton("Simpan", (dialog, which) -> {

                    String title = edtTitle.getText().toString().trim();
                    String date = edtDate.getText().toString().trim();
                    String time = edtTime.getText().toString().trim();

                    if (TextUtils.isEmpty(title)
                            || TextUtils.isEmpty(date)
                            || TextUtils.isEmpty(time)) {
                        return;
                    }

                    Schedule schedule =
                            new Schedule(title, date, time, false);

                    final android.content.Context context = requireContext();

                    new Thread(() -> {

                        DatabaseClient.getInstance(context)
                                .getDatabase()
                                .scheduleDao()
                                .insert(schedule);

                    }).start();

                    try {

                        SimpleDateFormat sdf =
                                new SimpleDateFormat(
                                        "dd MMMM yyyy HH:mm",
                                        new Locale("id","ID"));

                        Calendar cal = Calendar.getInstance();
                        cal.setTime(sdf.parse(date + " " + time));

                        new ReminderManager(requireContext())
                                .scheduleReminder(
                                        title,
                                        cal.get(Calendar.YEAR),
                                        cal.get(Calendar.MONTH),
                                        cal.get(Calendar.DAY_OF_MONTH),
                                        cal.get(Calendar.HOUR_OF_DAY),
                                        cal.get(Calendar.MINUTE));

                    } catch (ParseException e) {
                        e.printStackTrace();
                    }

                })
                .setNegativeButton("Batal", null)
                .show();

    }

    private void showOptionDialog(Schedule schedule) {

        String[] menu = {
                "Edit",
                "Hapus"
        };

        new AlertDialog.Builder(getContext())
                .setTitle(schedule.getTitle())
                .setItems(menu, (dialog, which) -> {

                    if (which == 0) {

                        showEditDialog(schedule);

                    } else {

                        final android.content.Context context = requireContext();

                        new Thread(() -> {

                            DatabaseClient.getInstance(context)
                                    .getDatabase()
                                    .scheduleDao()
                                    .delete(schedule);

                        }).start();

                    }

                })
                .show();

    }

    private void showEditDialog(Schedule schedule) {

        View dialogView = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_add_schedule, null);

        EditText edtTitle = dialogView.findViewById(R.id.edtTitle);
        EditText edtDate = dialogView.findViewById(R.id.edtDate);
        EditText edtTime = dialogView.findViewById(R.id.edtTime);

        Calendar calendar = Calendar.getInstance();

        edtDate.setOnClickListener(v -> {

            DatePickerDialog picker = new DatePickerDialog(
                    requireContext(),
                    (view, year, month, dayOfMonth) -> {

                        calendar.set(year, month, dayOfMonth);

                        SimpleDateFormat sdf =
                                new SimpleDateFormat(
                                        "dd MMMM yyyy",
                                        new Locale("id", "ID"));

                        edtDate.setText(sdf.format(calendar.getTime()));

                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));

            picker.show();

        });

        edtTime.setOnClickListener(v -> {

            TimePickerDialog picker = new TimePickerDialog(
                    requireContext(),
                    (view, hour, minute) -> {

                        edtTime.setText(
                                String.format(
                                        Locale.getDefault(),
                                        "%02d:%02d",
                                        hour,
                                        minute));

                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true);

            picker.show();

        });

        edtTitle.setText(schedule.getTitle());
        edtDate.setText(schedule.getDate());
        edtTime.setText(schedule.getTime());

        new AlertDialog.Builder(getContext())
                .setTitle("Edit Jadwal")
                .setView(dialogView)
                .setPositiveButton("Update", (dialog, which) -> {

                    schedule.setTitle(edtTitle.getText().toString());
                    schedule.setDate(edtDate.getText().toString());
                    schedule.setTime(edtTime.getText().toString());

                    final android.content.Context context = requireContext();

                    new Thread(() -> {

                        DatabaseClient.getInstance(context)
                                .getDatabase()
                                .scheduleDao()
                                .update(schedule);

                    }).start();

                })
                .setNegativeButton("Batal", null)
                .show();

    }

}
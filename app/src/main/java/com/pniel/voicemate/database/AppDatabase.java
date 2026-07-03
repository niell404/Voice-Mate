package com.pniel.voicemate.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.pniel.voicemate.dao.EmergencyContactDao;
import com.pniel.voicemate.dao.NoteDao;
import com.pniel.voicemate.dao.ScheduleDao;
import com.pniel.voicemate.entity.EmergencyContact;
import com.pniel.voicemate.entity.Note;
import com.pniel.voicemate.entity.Schedule;

@Database(
        entities = {
                Note.class,
                Schedule.class,
                EmergencyContact.class
        },
        version = 2,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract NoteDao noteDao();

    public abstract ScheduleDao scheduleDao();

    public abstract EmergencyContactDao emergencyContactDao();

}
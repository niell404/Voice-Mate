package com.pniel.voicemate.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.pniel.voicemate.entity.Schedule;

import java.util.List;

@Dao
public interface ScheduleDao {

    @Insert
    void insert(Schedule schedule);

    @Update
    void update(Schedule schedule);

    @Delete
    void delete(Schedule schedule);

    @Query("SELECT * FROM schedule ORDER BY id DESC")
    LiveData<List<Schedule>> getAllSchedule();

    @Query("SELECT * FROM schedule WHERE completed = 0 ORDER BY id DESC LIMIT 1")
    LiveData<Schedule> getLatestSchedule();

    @Query("DELETE FROM schedule")
    void deleteAll();

}
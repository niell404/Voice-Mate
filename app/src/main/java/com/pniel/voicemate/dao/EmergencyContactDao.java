package com.pniel.voicemate.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.pniel.voicemate.entity.EmergencyContact;

@Dao
public interface EmergencyContactDao {

    @Insert
    void insert(EmergencyContact contact);

    @Update
    void update(EmergencyContact contact);

    @Delete
    void delete(EmergencyContact contact);

    @Query("SELECT * FROM emergency_contact LIMIT 1")
    LiveData<EmergencyContact> getContact();

    @Query("DELETE FROM emergency_contact")
    void deleteAll();

}
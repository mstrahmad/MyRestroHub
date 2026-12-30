package com.smartresto.personal.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartresto.personal.database.entity.AppSettingsEntity;

@Dao
public interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 'default_settings' LIMIT 1")
    AppSettingsEntity getSettings();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSettings(AppSettingsEntity settings);
}
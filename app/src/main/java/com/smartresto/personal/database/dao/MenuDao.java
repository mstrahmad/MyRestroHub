package com.smartresto.personal.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartresto.personal.database.entity.MenuCategoryEntity;
import com.smartresto.personal.database.entity.MenuItemEntity;

import java.util.List;

@Dao
public interface MenuDao {
    @Query("SELECT * FROM menu_categories ORDER BY displayOrder ASC")
    List<MenuCategoryEntity> getAllCategories();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertCategory(MenuCategoryEntity category);

    @Query("DELETE FROM menu_categories WHERE name = :name")
    void deleteCategoryByName(String name);

    @Query("SELECT * FROM menu_items ORDER BY category ASC, name ASC")
    List<MenuItemEntity> getAllItems();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertItem(MenuItemEntity item);

    @Query("DELETE FROM menu_items WHERE id = :itemId")
    void deleteItemById(String itemId);
}
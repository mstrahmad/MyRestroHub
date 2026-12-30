package com.smartresto.personal.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartresto.personal.database.entity.PurchaseItemEntity;
import com.smartresto.personal.database.entity.PurchaseRecordEntity;
import com.smartresto.personal.database.entity.RawMaterialEntity;
import com.smartresto.personal.database.entity.StockLogEntity;

import java.util.List;

@Dao
public interface InventoryDao {
    @Query("SELECT * FROM raw_materials ORDER BY name ASC")
    List<RawMaterialEntity> getAllRawMaterials();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRawMaterial(RawMaterialEntity material);

    @Query("SELECT * FROM stock_logs ORDER BY dateStr DESC")
    List<StockLogEntity> getAllStockLogs();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertStockLog(StockLogEntity log);

    @Query("SELECT * FROM purchase_records ORDER BY dateStr DESC")
    List<PurchaseRecordEntity> getAllPurchaseRecords();

    @Query("SELECT * FROM purchase_items WHERE purchaseId = :purchaseId")
    List<PurchaseItemEntity> getItemsForPurchase(String purchaseId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertPurchaseRecord(PurchaseRecordEntity record);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertPurchaseItems(List<PurchaseItemEntity> items);
}
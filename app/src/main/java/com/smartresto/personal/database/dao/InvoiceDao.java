package com.smartresto.personal.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartresto.personal.database.entity.InvoiceEntity;
import com.smartresto.personal.database.entity.InvoiceItemEntity;

import java.util.List;

@Dao
public interface InvoiceDao {
    @Query("SELECT * FROM bill_invoices ORDER BY timestampMs DESC")
    List<InvoiceEntity> getAllInvoices();

    @Query("SELECT * FROM invoice_items WHERE invoiceNo = :invoiceNo")
    List<InvoiceItemEntity> getItemsForInvoice(String invoiceNo);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertInvoice(InvoiceEntity invoice);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertInvoiceItems(List<InvoiceItemEntity> items);
}
package com.smartresto.personal.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.smartresto.personal.database.dao.FinanceDao;
import com.smartresto.personal.database.dao.InventoryDao;
import com.smartresto.personal.database.dao.InvoiceDao;
import com.smartresto.personal.database.dao.MenuDao;
import com.smartresto.personal.database.dao.OrderDao;
import com.smartresto.personal.database.dao.RoomTableDao;
import com.smartresto.personal.database.dao.SettingsDao;
import com.smartresto.personal.database.dao.StaffDao;
import com.smartresto.personal.database.dao.SyncDao;
import com.smartresto.personal.database.entity.AppSettingsEntity;
import com.smartresto.personal.database.entity.CashbookEntryEntity;
import com.smartresto.personal.database.entity.CustomerEntity;
import com.smartresto.personal.database.entity.DeliveryRiderEntity;
import com.smartresto.personal.database.entity.EventEntity;
import com.smartresto.personal.database.entity.ExpenseEntity;
import com.smartresto.personal.database.entity.InvoiceEntity;
import com.smartresto.personal.database.entity.InvoiceItemEntity;
import com.smartresto.personal.database.entity.LedgerTransactionEntity;
import com.smartresto.personal.database.entity.MenuCategoryEntity;
import com.smartresto.personal.database.entity.MenuItemEntity;
import com.smartresto.personal.database.entity.OrderEntity;
import com.smartresto.personal.database.entity.OrderItemEntity;
import com.smartresto.personal.database.entity.PurchaseItemEntity;
import com.smartresto.personal.database.entity.PurchaseRecordEntity;
import com.smartresto.personal.database.entity.RawMaterialEntity;
import com.smartresto.personal.database.entity.RoomEntity;
import com.smartresto.personal.database.entity.StaffAttendanceEntity;
import com.smartresto.personal.database.entity.StaffMemberEntity;
import com.smartresto.personal.database.entity.StaffTransactionEntity;
import com.smartresto.personal.database.entity.StockLogEntity;
import com.smartresto.personal.database.entity.SyncQueueEntity;
import com.smartresto.personal.database.entity.TableEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {
                MenuCategoryEntity.class,
                MenuItemEntity.class,
                OrderEntity.class,
                OrderItemEntity.class,
                InvoiceEntity.class,
                InvoiceItemEntity.class,
                TableEntity.class,
                RoomEntity.class,
                EventEntity.class,
                CustomerEntity.class,
                LedgerTransactionEntity.class,
                CashbookEntryEntity.class,
                ExpenseEntity.class,
                RawMaterialEntity.class,
                StockLogEntity.class,
                PurchaseRecordEntity.class,
                PurchaseItemEntity.class,
                StaffMemberEntity.class,
                StaffAttendanceEntity.class,
                StaffTransactionEntity.class,
                DeliveryRiderEntity.class,
                AppSettingsEntity.class,
                SyncQueueEntity.class
        },
        version = 1,
        exportSchema = false
)
public abstract class SmartRestoDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "smartresto_database.db";
    private static volatile SmartRestoDatabase instance;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);

    public abstract MenuDao menuDao();
    public abstract OrderDao orderDao();
    public abstract InvoiceDao invoiceDao();
    public abstract RoomTableDao roomTableDao();
    public abstract FinanceDao financeDao();
    public abstract InventoryDao inventoryDao();
    public abstract StaffDao staffDao();
    public abstract SettingsDao settingsDao();
    public abstract SyncDao syncDao();

    public static SmartRestoDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (SmartRestoDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            SmartRestoDatabase.class,
                            DATABASE_NAME
                    )
                    .build();
                }
            }
        }
        return instance;
    }

    public static synchronized void closeDatabase() {
        if (instance != null) {
            try {
                if (instance.isOpen()) {
                    instance.close();
                }
            } catch (Exception ignored) {}
            instance = null;
        }
    }
}
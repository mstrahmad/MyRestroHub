package com.smartresto.personal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.smartresto.personal.database.entity.InvoiceEntity;
import com.smartresto.personal.database.entity.MenuCategoryEntity;
import com.smartresto.personal.database.entity.MenuItemEntity;

import org.junit.Test;

import java.nio.charset.StandardCharsets;

public class RoomDatabaseUnitTest {

    @Test
    public void testSHA256ChecksumCalculation() {
        String testData = "SmartResto_Test_Payload_12345";
        String hash = BackupRestoreEngine.calculateSHA256(testData.getBytes(StandardCharsets.UTF_8));
        assertNotNull(hash);
        assertEquals(64, hash.length());
    }

    @Test
    public void testMenuCategoryEntityCreation() {
        MenuCategoryEntity cat = new MenuCategoryEntity("cat_101", "Main Course", 1);
        assertEquals("cat_101", cat.id);
        assertEquals("Main Course", cat.name);
        assertEquals(1, cat.displayOrder);
    }

    @Test
    public void testMenuItemEntityCreation() {
        MenuItemEntity item = new MenuItemEntity("item_201", "Paneer Butter Masala", "Main Course", 280.0);
        assertEquals("item_201", item.id);
        assertEquals("Paneer Butter Masala", item.name);
        assertEquals(280.0, item.price, 0.001);
    }

    @Test
    public void testInvoiceEntityPrecision() {
        InvoiceEntity inv = new InvoiceEntity(
                "INV-9001",
                "Table 1",
                "DINE_IN",
                "Amit Kumar",
                "9876543210",
                360.00,
                0.00,
                18.00,
                378.00,
                "CASH",
                "PAID",
                System.currentTimeMillis(),
                "2026-10-15"
        );

        assertEquals("INV-9001", inv.invoiceNo);
        assertEquals(360.00, inv.subtotal, 0.001);
        assertEquals(18.00, inv.taxGst, 0.001);
        assertEquals(378.00, inv.grandTotal, 0.001);
    }
}
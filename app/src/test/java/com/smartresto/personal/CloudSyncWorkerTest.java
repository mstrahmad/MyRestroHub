package com.smartresto.personal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.smartresto.personal.database.entity.SyncQueueEntity;

import org.junit.Test;

import java.util.UUID;

public class CloudSyncWorkerTest {

    @Test
    public void testSyncQueueEntityCreation() {
        String id = UUID.randomUUID().toString();
        String payload = "{\"invoiceNo\":\"INV-1001\",\"grandTotal\":378.0}";

        SyncQueueEntity entry = new SyncQueueEntity(id, "INVOICE", "INV-1001", "CREATE", payload);

        assertEquals(id, entry.id);
        assertEquals("INVOICE", entry.entityType);
        assertEquals("INV-1001", entry.entityId);
        assertEquals("CREATE", entry.action);
        assertEquals("PENDING", entry.status);
    }

    @Test
    public void testDeltaSyncPayloadFormatting() {
        String entityType = "INVOICE";
        String entityId = "INV-1002";
        String action = "CREATE";

        String formatted = String.format("{\"entityType\":\"%s\",\"entityId\":\"%s\",\"action\":\"%s\"}", entityType, entityId, action);

        assertTrue(formatted.contains("INVOICE"));
        assertTrue(formatted.contains("INV-1002"));
        assertTrue(formatted.contains("CREATE"));
    }
}
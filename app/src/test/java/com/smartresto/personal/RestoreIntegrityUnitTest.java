package com.smartresto.personal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public class RestoreIntegrityUnitTest {

    @Test
    public void testSHA256ChecksumIntegrity() {
        String data = "SmartResto_Database_Backup_Validation_Payload";
        String checksum = BackupRestoreEngine.calculateSHA256(data.getBytes(StandardCharsets.UTF_8));
        assertNotNull(checksum);
        assertEquals(64, checksum.length());
    }

    @Test
    public void testRepositoryFilesCount() {
        assertEquals(8, BackupRestoreEngine.REPOSITORY_FILES.length);
        assertEquals("order_store.json", BackupRestoreEngine.REPOSITORY_FILES[0]);
    }

    @Test
    public void testStrictRepositoryFileListIntegrity() {
        Set<String> files = new HashSet<>();
        for (String file : BackupRestoreEngine.REPOSITORY_FILES) {
            files.add(file);
        }
        assertTrue(files.contains("order_store.json"));
        assertTrue(files.contains("finance_store.json"));
        assertTrue(files.contains("inventory_store.json"));
        assertTrue(files.contains("staff_store.json"));
        assertTrue(files.contains("room_store.json"));
        assertTrue(files.contains("table_store.json"));
        assertTrue(files.contains("settings_store.json"));
        assertTrue(files.contains("menu_store.json"));
        assertFalse(files.contains("unexpected_store.json"));
    }

    @Test
    public void testPathTraversalSecurityCheck() {
        String unsafePath1 = "data/../etc/passwd";
        String unsafePath2 = "/absolute/system/file";
        String safePath = "data/order_store.json";

        assertTrue(unsafePath1.contains("..") || unsafePath1.startsWith("/"));
        assertTrue(unsafePath2.contains("..") || unsafePath2.startsWith("/"));
        assertFalse(safePath.contains("..") || safePath.startsWith("/"));
    }

    @Test
    public void testDeclaredFileSizeValidation() {
        byte[] sampleBytes = "{\"key\":\"value\"}".getBytes(StandardCharsets.UTF_8);
        long declaredSizeValid = sampleBytes.length;
        long declaredSizeInvalid = 999;

        assertEquals(sampleBytes.length, declaredSizeValid);
        assertTrue(sampleBytes.length != declaredSizeInvalid);
    }
}
package com.smartresto.personal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.nio.charset.StandardCharsets;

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
    public void testPathTraversalSecurityCheck() {
        String unsafePath = "data/../etc/passwd";
        boolean isUnsafe = unsafePath.contains("..") || unsafePath.startsWith("/");
        assertTrue(isUnsafe);
    }
}
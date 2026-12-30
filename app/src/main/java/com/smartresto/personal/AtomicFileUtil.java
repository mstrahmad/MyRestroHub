package com.smartresto.personal;

import android.util.AtomicFile;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class AtomicFileUtil {

    private static final String TAG = "AtomicFileUtil";

    public static String readString(File file) throws Exception {
        if (!file.exists()) {
            return null;
        }
        AtomicFile atomicFile = new AtomicFile(file);
        try (FileInputStream fis = atomicFile.openRead()) {
            byte[] buffer = new byte[(int) file.length()];
            int read = fis.read(buffer);
            if (read > 0) {
                return new String(buffer, 0, read, StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    public static void writeString(File file, String content) throws Exception {
        AtomicFile atomicFile = new AtomicFile(file);
        FileOutputStream fos = null;
        try {
            fos = atomicFile.startWrite();
            byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
            fos.write(bytes, 0, bytes.length);
            atomicFile.finishWrite(fos);
        } catch (Exception e) {
            Log.e(TAG, "Error writing atomic file: " + file.getName(), e);
            if (fos != null) {
                atomicFile.failWrite(fos);
            }
            throw e;
        }
    }
}
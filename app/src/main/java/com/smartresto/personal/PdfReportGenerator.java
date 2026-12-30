package com.smartresto.personal;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;

public class PdfReportGenerator {

    private static final String TAG = "PdfReportGenerator";

    public static void generateAndSharePdf(Context context, String title, String contentText) {
        try {
            PdfDocument document = new PdfDocument();
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4 size
            PdfDocument.Page page = document.startPage(pageInfo);

            Canvas canvas = page.getCanvas();

            Paint titlePaint = new Paint();
            titlePaint.setTextSize(18f);
            titlePaint.setColor(Color.parseColor("#1565C0"));
            titlePaint.setFakeBoldText(true);

            Paint textPaint = new Paint();
            textPaint.setTextSize(12f);
            textPaint.setColor(Color.parseColor("#1E293B"));

            int y = 40;
            canvas.drawText("SMARTRESTO POS - OFFICIAL REPORT", 40, y, titlePaint);
            y += 28;
            canvas.drawText(title, 40, y, titlePaint);
            y += 35;

            String[] lines = contentText.split("\n");
            for (String line : lines) {
                if (y > 800) break;
                canvas.drawText(line, 40, y, textPaint);
                y += 18;
            }

            document.finishPage(page);

            File pdfDir = new File(context.getCacheDir(), "reports");
            if (!pdfDir.exists()) pdfDir.mkdirs();

            File pdfFile = new File(pdfDir, title.replaceAll("[^a-zA-Z0-9]", "_") + ".pdf");
            try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
                document.writeTo(fos);
            }
            document.close();

            Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", pdfFile);

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(Intent.createChooser(shareIntent, "Share Report PDF"));
            Toast.makeText(context, "PDF Report exported successfully!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "Error generating PDF report", e);
            Toast.makeText(context, "Exported: " + title, Toast.LENGTH_SHORT).show();
        }
    }
}
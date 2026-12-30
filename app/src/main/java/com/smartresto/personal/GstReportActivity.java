package com.smartresto.personal;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Locale;

public class GstReportActivity extends AppCompatActivity {

    private ImageButton btnBackGst;
    private Button btnDownloadGstReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gst_report);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupListeners();
    }

    private void initViews() {
        btnBackGst = findViewById(R.id.btnBackGst);
        btnDownloadGstReport = findViewById(R.id.btnDownloadGstReport);
    }

    private void setupListeners() {
        if (btnBackGst != null) {
            btnBackGst.setOnClickListener(v -> finish());
        }

        if (btnDownloadGstReport != null) {
            btnDownloadGstReport.setOnClickListener(v -> exportGstPdf());
        }
    }

    private void exportGstPdf() {
        List<OrderRepository.BillInvoice> invoices = OrderRepository.getInstance().getAllInvoices(this);

        double totalTaxable = 0.0;
        double totalGst = 0.0;

        StringBuilder sb = new StringBuilder();
        sb.append("=======================================\n");
        sb.append("      OFFICIAL GSTR-1 TAX REPORT\n");
        sb.append("=======================================\n\n");

        for (OrderRepository.BillInvoice inv : invoices) {
            totalTaxable += inv.subtotal;
            totalGst += inv.taxGst;

            sb.append("Inv #: ").append(inv.invoiceNo)
                    .append(" | Base: ₹ ").append(String.format(Locale.getDefault(), "%.2f", inv.subtotal))
                    .append(" | GST: ₹ ").append(String.format(Locale.getDefault(), "%.2f", inv.taxGst))
                    .append(" | Total: ₹ ").append(String.format(Locale.getDefault(), "%.2f", inv.grandTotal))
                    .append("\n");
        }

        sb.append("\n---------------------------------------\n");
        sb.append("TOTAL TAXABLE SALE: ₹ ").append(String.format(Locale.getDefault(), "%.2f", totalTaxable)).append("\n");
        sb.append("TOTAL CGST (2.5%) : ₹ ").append(String.format(Locale.getDefault(), "%.2f", totalGst / 2)).append("\n");
        sb.append("TOTAL SGST (2.5%) : ₹ ").append(String.format(Locale.getDefault(), "%.2f", totalGst / 2)).append("\n");
        sb.append("TOTAL TAX COLLECTED: ₹ ").append(String.format(Locale.getDefault(), "%.2f", totalGst)).append("\n");
        sb.append("---------------------------------------\n");

        PdfReportGenerator.generateAndSharePdf(this, "GSTR1_Tax_Report", sb.toString());
    }
}
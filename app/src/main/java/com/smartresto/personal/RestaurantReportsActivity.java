package com.smartresto.personal;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.card.MaterialCardView;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RestaurantReportsActivity extends AppCompatActivity {

    private Toolbar toolbarRestaurantReports;
    private MaterialCardView btnDownloadSalesPdf;
    private MaterialCardView btnBillWisePdf;
    private MaterialCardView btnItemWisePdf;
    private MaterialCardView btnPaymentModePdf;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_reports);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        setupListeners();
    }

    private void initViews() {
        toolbarRestaurantReports = findViewById(R.id.toolbarRestaurantReports);
        btnDownloadSalesPdf = findViewById(R.id.btnDownloadSalesPdf);
        btnBillWisePdf = findViewById(R.id.btnBillWisePdf);
        btnItemWisePdf = findViewById(R.id.btnItemWisePdf);
        btnPaymentModePdf = findViewById(R.id.btnPaymentModePdf);
    }

    private void setupToolbar() {
        if (toolbarRestaurantReports != null) {
            setSupportActionBar(toolbarRestaurantReports);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("GST & Reports");
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupListeners() {
        if (btnDownloadSalesPdf != null) {
            btnDownloadSalesPdf.setOnClickListener(v -> generateSalesSummaryReport());
        }

        if (btnBillWisePdf != null) {
            btnBillWisePdf.setOnClickListener(v -> generateBillWiseReport());
        }

        if (btnItemWisePdf != null) {
            btnItemWisePdf.setOnClickListener(v -> generateItemWiseReport());
        }

        if (btnPaymentModePdf != null) {
            btnPaymentModePdf.setOnClickListener(v -> generatePaymentModeReport());
        }
    }

    private void showPreviewDialog(String title, String subtitle, String reportText) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_report_preview);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvTitle = dialog.findViewById(R.id.tvPreviewTitle);
        TextView tvSubtitle = dialog.findViewById(R.id.tvPreviewSubtitle);
        TextView tvContent = dialog.findViewById(R.id.tvPreviewText);
        Button btnClose = dialog.findViewById(R.id.btnClosePreview);
        Button btnDownload = dialog.findViewById(R.id.btnDownloadPdf);

        if (tvTitle != null) tvTitle.setText(title);
        if (tvSubtitle != null) tvSubtitle.setText(subtitle);
        if (tvContent != null) tvContent.setText(reportText);

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnDownload != null) {
            btnDownload.setOnClickListener(v -> {
                PdfReportGenerator.generateAndSharePdf(this, title, reportText);
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    private void generateSalesSummaryReport() {
        List<OrderRepository.BillInvoice> invoices = OrderRepository.getInstance().getAllInvoices(this);
        List<FinanceRepository.ExpenseEntry> expenses = FinanceRepository.getInstance().getExpenses(this);

        double totalSales = 0.0;
        double totalTax = 0.0;
        for (OrderRepository.BillInvoice inv : invoices) {
            totalSales += inv.grandTotal;
            totalTax += inv.taxGst;
        }

        double totalExpenses = 0.0;
        for (FinanceRepository.ExpenseEntry exp : expenses) {
            totalExpenses += exp.amount;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("---------------------------------------\n");
        sb.append("       SALES SUMMARY REPORT\n");
        sb.append("---------------------------------------\n\n");
        sb.append("Total Invoices Issued : ").append(invoices.size()).append("\n");
        sb.append("Gross Realized Sales  : ₹ ").append(String.format(Locale.getDefault(), "%.2f", totalSales)).append("\n");
        sb.append("GST Tax Collected     : ₹ ").append(String.format(Locale.getDefault(), "%.2f", totalTax)).append("\n");
        sb.append("Total Business Expense: ₹ ").append(String.format(Locale.getDefault(), "%.2f", totalExpenses)).append("\n");
        sb.append("Net Realized Profit   : ₹ ").append(String.format(Locale.getDefault(), "%.2f", totalSales - totalExpenses)).append("\n\n");
        sb.append("Generated by SmartResto Offline Engine\n");

        showPreviewDialog("Sales Summary Report", "Realized sales & tax overview", sb.toString());
    }

    private void generateBillWiseReport() {
        List<OrderRepository.BillInvoice> invoices = OrderRepository.getInstance().getAllInvoices(this);

        StringBuilder sb = new StringBuilder();
        sb.append("---------------------------------------\n");
        sb.append("       BILL-WISE SALES REPORT\n");
        sb.append("---------------------------------------\n\n");

        for (OrderRepository.BillInvoice inv : invoices) {
            sb.append("Invoice #: ").append(inv.invoiceNo).append("\n");
            sb.append("Date     : ").append(inv.dateStr).append("\n");
            sb.append("Customer : ").append(inv.customerName).append("\n");
            sb.append("Mode     : ").append(inv.paymentMode).append("\n");
            sb.append("Total    : ₹ ").append(String.format(Locale.getDefault(), "%.2f", inv.grandTotal)).append("\n");
            sb.append("---------------------------------------\n");
        }

        showPreviewDialog("Bill-Wise Sales Report", "Complete invoice breakdown", sb.toString());
    }

    private void generateItemWiseReport() {
        List<OrderRepository.BillInvoice> invoices = OrderRepository.getInstance().getAllInvoices(this);

        Map<String, Integer> countMap = new HashMap<>();
        Map<String, Double> revMap = new HashMap<>();

        for (OrderRepository.BillInvoice inv : invoices) {
            for (OrderRepository.OrderItem item : inv.items) {
                countMap.put(item.name, countMap.getOrDefault(item.name, 0) + item.quantity);
                revMap.put(item.name, revMap.getOrDefault(item.name, 0.0) + (item.price * item.quantity));
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("---------------------------------------\n");
        sb.append("       ITEM-WISE PERFORMANCE REPORT\n");
        sb.append("---------------------------------------\n\n");

        for (String itemName : countMap.keySet()) {
            sb.append("Item: ").append(itemName).append("\n");
            sb.append("  Qty Sold: ").append(countMap.get(itemName)).append("\n");
            sb.append("  Revenue : ₹ ").append(String.format(Locale.getDefault(), "%.2f", revMap.get(itemName))).append("\n");
            sb.append("---------------------------------------\n");
        }

        showPreviewDialog("Item-Wise Sales Report", "Dishes & quantity breakdown", sb.toString());
    }

    private void generatePaymentModeReport() {
        List<OrderRepository.BillInvoice> invoices = OrderRepository.getInstance().getAllInvoices(this);

        double cash = 0.0;
        double upi = 0.0;
        double udhar = 0.0;

        for (OrderRepository.BillInvoice inv : invoices) {
            if ("CASH".equalsIgnoreCase(inv.paymentMode)) cash += inv.grandTotal;
            else if ("UPI".equalsIgnoreCase(inv.paymentMode)) upi += inv.grandTotal;
            else if ("UDHAR".equalsIgnoreCase(inv.paymentMode) || "DUE".equalsIgnoreCase(inv.paymentMode)) udhar += inv.grandTotal;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("---------------------------------------\n");
        sb.append("       PAYMENT MODE BREAKDOWN\n");
        sb.append("---------------------------------------\n\n");
        sb.append("Cash Realized Galla : ₹ ").append(String.format(Locale.getDefault(), "%.2f", cash)).append("\n");
        sb.append("UPI / Online Bank   : ₹ ").append(String.format(Locale.getDefault(), "%.2f", upi)).append("\n");
        sb.append("Udhar / Due Balance : ₹ ").append(String.format(Locale.getDefault(), "%.2f", udhar)).append("\n\n");
        sb.append("Total Revenue       : ₹ ").append(String.format(Locale.getDefault(), "%.2f", cash + upi + udhar)).append("\n");

        showPreviewDialog("Payment Mode Report", "Cash vs UPI vs Udhar breakdown", sb.toString());
    }
}
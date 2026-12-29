package com.example.invoice;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.Locale;

public class activity_view_invoice extends AppCompatActivity {

    private WebView wvInvoicePreview;
    private TextView tvTemplateBadge;
    private Button btnShare, btnPrint;

    private Invoice invoice;
    private String businessName = "";
    private String businessAddress = "";
    private String businessPhone = "";
    private String businessTaxId = "";
    private String logoBase64String = "";
    private boolean printLaunched = false;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CompatHelper.enableEdgeToEdge(this);
        setContentView(R.layout.activity_view_invoice);
        CompatHelper.applySafeInsets(findViewById(R.id.main), false);

        invoice = CompatHelper.getSerializableExtra(getIntent(), "INVOICE", Invoice.class);
        if (invoice == null) {
            Toast.makeText(this, "Failed to load invoice details.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        View btnBack = findViewById(R.id.btnBackView);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        wvInvoicePreview = findViewById(R.id.wvInvoicePreview);
        tvTemplateBadge = findViewById(R.id.tvTemplateBadge);
        btnShare = findViewById(R.id.btnShare);
        btnPrint = findViewById(R.id.btnPrint);

        if (wvInvoicePreview != null) {
            WebSettings settings = wvInvoicePreview.getSettings();
            settings.setLoadWithOverviewMode(true);
            settings.setUseWideViewPort(true);
            settings.setBuiltInZoomControls(true);
            settings.setDisplayZoomControls(false);
            settings.setJavaScriptEnabled(false);
        }

        // Set template badge label
        String tpl = invoice.getTemplate() != null ? invoice.getTemplate().toLowerCase(Locale.ROOT) : "classic";
        if (tvTemplateBadge != null) {
            if ("minimal".equals(tpl)) {
                tvTemplateBadge.setText("Modern Minimal");
            } else if ("compact".equals(tpl)) {
                tvTemplateBadge.setText("Compact Receipt");
            } else {
                tvTemplateBadge.setText("Classic Executive");
            }
        }

        loadBusinessProfileAndRender();

        btnPrint.setOnClickListener(v -> printInvoice());
        btnShare.setOnClickListener(v -> shareInvoiceText());
    }

    private void loadBusinessProfileAndRender() {
        // 1. Prefer invoice snapshot
        if (invoice.getBusinessName() != null && !invoice.getBusinessName().isEmpty()) {
            businessName = invoice.getBusinessName();
            businessAddress = invoice.getBusinessAddress();
            businessPhone = invoice.getBusinessPhone();
            businessTaxId = invoice.getBusinessTaxId();
            logoBase64String = invoice.getBusinessLogoBase64();
            renderPreview();
            return;
        }

        // 2. Local cache fallback
        SharedPreferences prefs = getSharedPreferences("InvoixPrefs", MODE_PRIVATE);
        businessName = prefs.getString("businessName", "Your Business");
        businessAddress = prefs.getString("businessAddress", "");
        businessPhone = prefs.getString("businessPhone", "");
        businessTaxId = prefs.getString("businessTaxId", "");
        logoBase64String = prefs.getString("businessLogoBase64", "");
        renderPreview();

        // 3. Refresh from Firestore if available
        FirebaseHelper.getInstance().getUserProfile(task -> {
            if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                DocumentSnapshot doc = task.getResult();
                String bn = doc.getString("businessName");
                if (bn != null && !bn.isEmpty()) businessName = bn;
                String ba = doc.getString("businessAddress");
                if (ba != null) businessAddress = ba;
                String bp = doc.getString("businessPhone");
                if (bp != null) businessPhone = bp;
                String bt = doc.getString("taxId");
                if (bt != null) businessTaxId = bt;
                String bl = doc.getString("logoBase64");
                if (bl != null) logoBase64String = bl;
                renderPreview();
            }
        });
    }

    private void renderPreview() {
        if (wvInvoicePreview == null || invoice == null) return;
        String html = InvoiceTemplateRenderer.render(
                invoice,
                LocalDatabaseHelper.getCurrencySymbol(this),
                businessName,
                businessAddress,
                businessPhone,
                businessTaxId,
                logoBase64String
        );
        wvInvoicePreview.loadDataWithBaseURL(null, html, "text/html", "utf-8", null);
    }

    private void printInvoice() {
        if (wvInvoicePreview == null) return;
        PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
        if (printManager != null) {
            String jobName = "Invoice_" + invoice.getInvoiceNumber();
            PrintDocumentAdapter printAdapter = wvInvoicePreview.createPrintDocumentAdapter(jobName);
            PrintAttributes.Builder attrBuilder = new PrintAttributes.Builder();
            String tpl = invoice.getTemplate() != null ? invoice.getTemplate().toLowerCase(Locale.ROOT) : "classic";
            if ("compact".equals(tpl)) {
                attrBuilder.setMediaSize(PrintAttributes.MediaSize.ISO_A5);
            } else {
                attrBuilder.setMediaSize(PrintAttributes.MediaSize.ISO_A4);
            }
            printManager.print(jobName, printAdapter, attrBuilder.build());
            printLaunched = true;
        } else {
            Toast.makeText(this, "Printing is not supported on this device.", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareInvoiceText() {
        String currencySymbol = LocalDatabaseHelper.getCurrencySymbol(this);
        StringBuilder sb = new StringBuilder();
        sb.append("--- INVOICE ---\n");
        sb.append("From: ").append(businessName != null && !businessName.isEmpty() ? businessName : "Our Business").append("\n");
        sb.append("Invoice No: ").append(invoice.getInvoiceNumber()).append("\n");
        sb.append("To: ").append(invoice.getClientName()).append("\n");
        sb.append("Due Date: ").append(invoice.getDueDate()).append("\n\n");
        sb.append("Items:\n");
        for (InvoiceItem item : invoice.getItems()) {
            sb.append("- ").append(item.getName()).append(": ")
                    .append(String.format(Locale.getDefault(), "%s%.2f", currencySymbol, item.getPrice())).append("\n");
        }
        sb.append("\nTax Rate: ").append(String.format(Locale.getDefault(), "%.1f%%", invoice.getTaxRate())).append("\n");
        sb.append("Total Amount: ").append(String.format(Locale.getDefault(), "%s%.2f", currencySymbol, invoice.getTotalAmount())).append("\n");
        sb.append("Status: ").append(invoice.getStatus() != null ? invoice.getStatus() : "Pending");

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Invoice " + invoice.getInvoiceNumber());
        shareIntent.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(shareIntent, "Share Invoice"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (printLaunched) {
            printLaunched = false;
            LocalDatabaseHelper.saveInvoiceLocally(this, invoice);
            Toast.makeText(this, "Invoice saved with template: " + (invoice.getTemplate() != null ? invoice.getTemplate() : "classic"), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (wvInvoicePreview != null) {
            wvInvoicePreview.destroy();
        }
        super.onDestroy();
    }
}

package com.example.invoice;

import android.text.TextUtils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

/**
 * Generates three genuinely distinct, print-ready HTML/CSS billing templates
 * for Invoix: Classic Executive, Modern Minimal, and Compact Receipt.
 */
public final class InvoiceTemplateRenderer {

    private InvoiceTemplateRenderer() {}

    public static String render(
            Invoice invoice,
            String currencySymbol,
            String bizName,
            String bizAddress,
            String bizPhone,
            String bizTaxId,
            String logoBase64
    ) {
        String template = invoice.getTemplate() != null
                ? invoice.getTemplate().toLowerCase(Locale.ROOT).trim()
                : "classic";

        String safeBizName = esc(nonEmpty(bizName, "Your Business"));
        String safeAddr = nonEmpty(bizAddress, "");
        String safePhone = nonEmpty(bizPhone, "");
        String safeTaxId = nonEmpty(bizTaxId, "");
        String safeClient = esc(nonEmpty(invoice.getClientName(), "Customer"));
        String safeEmail = esc(nonEmpty(invoice.getClientEmail(), ""));
        String safeInvNo = esc(nonEmpty(invoice.getInvoiceNumber(), "001"));
        String safeDue = esc(nonEmpty(invoice.getDueDate(), "-"));
        String safeStatus = esc(nonEmpty(invoice.getStatus(), "Pending"));
        boolean isPaid = safeStatus.toLowerCase(Locale.ROOT).startsWith("paid");

        double subtotal = 0;
        List<InvoiceItem> items = invoice.getItems();
        if (items != null) {
            for (InvoiceItem it : items) {
                subtotal += it.getPrice();
            }
        }
        double taxRate = invoice.getTaxRate();
        double taxAmount = subtotal * (taxRate / 100.0);
        double total = invoice.getTotalAmount() > 0 ? invoice.getTotalAmount() : (subtotal + taxAmount);

        String logoClean = logoBase64 != null ? logoBase64.replaceAll("\\s", "") : "";
        String logoHtmlClassic = !logoClean.isEmpty()
                ? "<img src='data:image/png;base64," + logoClean + "' style='width:52px;height:52px;border-radius:10px;object-fit:contain;background:#fff;padding:4px;'/>"
                : "<div class='logo-box'>" + esc(initials(bizName)) + "</div>";
        String logoHtmlMinimal = !logoClean.isEmpty()
                ? "<img src='data:image/png;base64," + logoClean + "' style='max-height:44px;max-width:120px;object-fit:contain;margin-bottom:6px;display:block;'/>"
                : "";

        switch (template) {
            case "minimal":
                return renderMinimal(safeBizName, safeAddr, safePhone, safeTaxId, logoHtmlMinimal,
                        safeClient, safeEmail, safeInvNo, safeDue, safeStatus, isPaid,
                        items, currencySymbol, subtotal, taxRate, taxAmount, total);
            case "compact":
                return renderCompact(safeBizName, safeAddr, safePhone, safeTaxId,
                        safeClient, safeEmail, safeInvNo, safeDue, safeStatus, isPaid,
                        items, currencySymbol, subtotal, taxRate, taxAmount, total);
            case "classic":
            default:
                return renderClassic(safeBizName, safeAddr, safePhone, safeTaxId, logoHtmlClassic,
                        safeClient, safeEmail, safeInvNo, safeDue, safeStatus, isPaid,
                        items, currencySymbol, subtotal, taxRate, taxAmount, total);
        }
    }

    private static String renderClassic(
            String bizName, String addr, String phone, String taxId, String logoHtml,
            String client, String email, String invNo, String due, String status, boolean isPaid,
            List<InvoiceItem> items, String sym, double subtotal, double taxRate, double taxAmt, double total
    ) {
        StringBuilder bizMeta = new StringBuilder();
        if (!addr.isEmpty()) bizMeta.append("<div>").append(esc(addr)).append("</div>");
        if (!phone.isEmpty()) bizMeta.append("<div>Phone: ").append(esc(phone)).append("</div>");
        if (!taxId.isEmpty()) bizMeta.append("<div>Tax ID: ").append(esc(taxId)).append("</div>");
        if (bizMeta.length() == 0) bizMeta.append("<div>Official Tax Invoice · Commercial Billing</div>");

        StringBuilder rows = new StringBuilder();
        if (items != null) {
            for (int i = 0; i < items.size(); i++) {
                InvoiceItem it = items.get(i);
                rows.append("<tr>")
                        .append("<td class='c-num'>").append(String.format(Locale.US, "%02d", i + 1)).append("</td>")
                        .append("<td><strong>").append(esc(it.getName())).append("</strong></td>")
                        .append("<td class='c-amt'>").append(fmt(sym, it.getPrice())).append("</td>")
                        .append("</tr>");
            }
        }

        String statusClass = isPaid ? "st-paid" : "st-pending";
        String taxLine = taxRate > 0
                ? "<div class='t-row'><span>Tax (" + fmtRate(taxRate) + "%)</span><span>" + fmt(sym, taxAmt) + "</span></div>"
                : "";
        String noteLine = isPaid
                ? "• Payment status: " + status + ".<br>"
                : "• Please pay by " + due + ".<br>";

        return "<!DOCTYPE html><html><head><meta charset='UTF-8'><style>"
                + "@page{margin:0;} *{box-sizing:border-box;margin:0;padding:0;}"
                + "body{font-family:sans-serif;background:#FFFFFF;color:#12240A;}"
                + ".banner{background:#2B5715;color:#FFFFFF;padding:28px 32px;display:flex;justify-content:space-between;align-items:center;}"
                + ".brand{display:flex;align-items:center;gap:12px;}"
                + ".logo-box{width:46px;height:46px;border-radius:10px;background:#E8F6DC;color:#234512;font-weight:800;font-size:16px;display:flex;align-items:center;justify-content:center;}"
                + ".biz-name{font-size:21px;font-weight:800;}"
                + ".biz-sub{font-size:11px;color:#BCE29F;margin-top:3px;line-height:1.4;}"
                + ".doc-right{text-align:right;}"
                + ".doc-title{font-size:26px;font-weight:800;letter-spacing:2px;}"
                + ".inv-pill{display:inline-block;margin-top:6px;background:rgba(232,246,220,0.2);border:1px solid #BCE29F;color:#E8F6DC;padding:3px 10px;border-radius:99px;font-size:11px;font-weight:700;}"
                + ".strip{height:5px;background:#86C65C;}"
                + ".content{padding:24px 32px;}"
                + ".meta-grid{display:flex;gap:14px;margin-bottom:22px;}"
                + ".card{flex:1;border:1px solid #BCE29F;border-radius:8px;overflow:hidden;background:#F8FCF4;}"
                + ".card-h{background:#E8F6DC;padding:6px 12px;font-size:10px;font-weight:800;letter-spacing:0.8px;color:#234512;text-transform:uppercase;border-bottom:1px solid #BCE29F;}"
                + ".card-b{padding:10px 12px;font-size:12px;line-height:1.55;}"
                + ".c-name{font-size:15px;font-weight:700;margin-bottom:2px;}"
                + ".kv{display:flex;justify-content:space-between;margin-bottom:3px;}"
                + ".st-paid{display:inline-block;background:#BCE29F;color:#12240A;font-size:10px;font-weight:800;padding:2px 8px;border-radius:99px;}"
                + ".st-pending{display:inline-block;background:#FCE6B8;color:#7A4600;font-size:10px;font-weight:800;padding:2px 8px;border-radius:99px;}"
                + "table{width:100%;border-collapse:collapse;margin-bottom:20px;}"
                + "th{background:#234512;color:#FFFFFF;padding:10px;font-size:11px;text-transform:uppercase;letter-spacing:0.6px;border:1px solid #234512;text-align:left;}"
                + "th.c-num,td.c-num{width:40px;text-align:center;color:#496339;}"
                + "th.c-amt,td.c-amt{width:120px;text-align:right;font-weight:700;}"
                + "td{padding:10px;font-size:12.5px;border:1px solid #D3E9C1;}"
                + "tr:nth-child(even) td{background:#F5FBF0;}"
                + ".sum-row{display:flex;justify-content:space-between;align-items:flex-start;gap:16px;flex-wrap:wrap;}"
                + ".note{flex:1;min-width:160px;background:#F8FCF4;border-left:4px solid #57A02B;padding:10px 12px;font-size:11px;color:#496339;line-height:1.55;}"
                + ".note-t{font-size:10px;font-weight:800;color:#234512;text-transform:uppercase;margin-bottom:4px;}"
                + ".tbox{min-width:210px;border:1px solid #BCE29F;border-radius:8px;overflow:hidden;}"
                + ".t-row{display:flex;justify-content:space-between;padding:8px 12px;font-size:12px;border-bottom:1px solid #E8F6DC;}"
                + ".t-grand{display:flex;justify-content:space-between;align-items:center;padding:11px 12px;background:#3B6E1D;color:#FFFFFF;font-weight:800;font-size:15px;}"
                + ".footer{margin-top:34px;padding:16px 32px 22px;border-top:2px solid #E8F6DC;display:flex;justify-content:space-between;align-items:flex-end;}"
                + ".sig{width:140px;text-align:center;border-top:1px solid #234512;padding-top:5px;font-size:10px;font-weight:700;color:#234512;text-transform:uppercase;}"
                + ".bbar{background:#12240A;color:#BCE29F;font-size:9px;text-align:center;padding:8px;letter-spacing:1px;text-transform:uppercase;}"
                + "</style></head><body>"
                + "<div class='banner'><div class='brand'>" + logoHtml
                + "<div><div class='biz-name'>" + bizName + "</div><div class='biz-sub'>" + bizMeta + "</div></div></div>"
                + "<div class='doc-right'><div class='doc-title'>INVOICE</div><div class='inv-pill'>#" + invNo + "</div></div></div>"
                + "<div class='strip'></div>"
                + "<div class='content'>"
                + "<div class='meta-grid'>"
                + "<div class='card'><div class='card-h'>Billed To</div><div class='card-b'><div class='c-name'>" + client + "</div>"
                + (!email.isEmpty() ? "<div style='color:#496339;'>" + email + "</div>" : "") + "</div></div>"
                + "<div class='card'><div class='card-h'>Invoice Details</div><div class='card-b'>"
                + "<div class='kv'><span style='color:#496339;'>Invoice No:</span><strong>" + invNo + "</strong></div>"
                + "<div class='kv'><span style='color:#496339;'>Due Date:</span><strong>" + due + "</strong></div>"
                + "<div class='kv'><span style='color:#496339;'>Status:</span><span class='" + statusClass + "'>" + status + "</span></div>"
                + "</div></div></div>"
                + "<table><thead><tr><th class='c-num'>#</th><th>Item Description</th><th class='c-amt'>Amount</th></tr></thead><tbody>"
                + rows + "</tbody></table>"
                + "<div class='sum-row'>"
                + "<div class='note'><div class='note-t'>Payment &amp; Terms</div>• Thank you for choosing " + bizName + ".<br>" + noteLine + "• Quote Invoice #" + invNo + " for queries.</div>"
                + "<div class='tbox'><div class='t-row'><span>Subtotal</span><strong>" + fmt(sym, subtotal) + "</strong></div>"
                + taxLine
                + "<div class='t-grand'><span>TOTAL</span><span>" + fmt(sym, total) + "</span></div></div>"
                + "</div></div>"
                + "<div class='footer'><div><strong style='font-size:12px;color:#234512;'>Thank you for your business!</strong><div style='font-size:10px;color:#496339;margin-top:2px;'>Generated by Invoix</div></div>"
                + "<div class='sig'>Authorized Signature</div></div>"
                + "<div class='bbar'>CLASSIC EXECUTIVE · CREATE. SEND. GET PAID.</div>"
                + "</body></html>";
    }

    private static String renderMinimal(
            String bizName, String addr, String phone, String taxId, String logoHtml,
            String client, String email, String invNo, String due, String status, boolean isPaid,
            List<InvoiceItem> items, String sym, double subtotal, double taxRate, double taxAmt, double total
    ) {
        StringBuilder bizMeta = new StringBuilder("Modern Minimal Invoice");
        if (!addr.isEmpty()) bizMeta.append(" · ").append(esc(addr));
        if (!phone.isEmpty()) bizMeta.append("<br>").append(esc(phone));
        if (!taxId.isEmpty()) bizMeta.append(" · Tax ID: ").append(esc(taxId));

        StringBuilder rows = new StringBuilder();
        if (items != null) {
            for (InvoiceItem it : items) {
                rows.append("<tr><td><strong>").append(esc(it.getName()))
                        .append("</strong></td><td class='amt'>").append(fmt(sym, it.getPrice())).append("</td></tr>");
            }
        }

        String pillBg = isPaid ? "#BCE29F" : "#FCE6B8";
        String pillFg = isPaid ? "#12240A" : "#7A4600";
        String taxLine = taxRate > 0
                ? "<div class='s-row'><span>Tax (" + fmtRate(taxRate) + "%)</span><span>" + fmt(sym, taxAmt) + "</span></div>"
                : "";

        return "<!DOCTYPE html><html><head><meta charset='UTF-8'><style>"
                + "@page{margin:0;} *{box-sizing:border-box;margin:0;padding:0;}"
                + "body{font-family:sans-serif;background:#FFFFFF;color:#12240A;padding:34px 30px;}"
                + ".top{display:flex;justify-content:space-between;align-items:flex-start;padding-bottom:20px;border-bottom:2px solid #12240A;}"
                + ".biz{font-size:18px;font-weight:800;}"
                + ".biz-sub{font-size:10.5px;color:#5E7351;margin-top:4px;line-height:1.45;}"
                + ".big{font-size:32px;font-weight:300;letter-spacing:-1px;color:#3B6E1D;line-height:1;}"
                + ".pill{display:inline-block;margin-top:8px;background:" + pillBg + ";color:" + pillFg + ";font-size:10px;font-weight:700;padding:3px 10px;border-radius:99px;text-transform:uppercase;letter-spacing:0.4px;}"
                + ".meta{display:flex;justify-content:space-between;gap:12px;padding:20px 0 24px;border-bottom:1px solid #E2ECD9;}"
                + ".ml{font-size:9.5px;font-weight:700;text-transform:uppercase;letter-spacing:1.2px;color:#6B825E;margin-bottom:5px;}"
                + ".mv{font-size:14px;font-weight:700;color:#12240A;}"
                + ".ms{font-size:11.5px;color:#5E7351;margin-top:2px;}"
                + "table{width:100%;border-collapse:collapse;margin-top:24px;}"
                + "th{text-align:left;padding:0 0 10px;font-size:9.5px;font-weight:700;text-transform:uppercase;letter-spacing:1.2px;color:#6B825E;border-bottom:1.5px solid #12240A;}"
                + "th.amt,td.amt{text-align:right;}"
                + "td{padding:15px 0;font-size:13.5px;border-bottom:1px solid #E5EEDF;}"
                + ".sum-wrap{margin-top:22px;display:flex;justify-content:flex-end;}"
                + ".sum{width:220px;}"
                + ".s-row{display:flex;justify-content:space-between;padding:6px 0;font-size:12px;color:#496339;}"
                + ".s-row span:last-child{font-weight:600;color:#12240A;}"
                + ".s-div{border-top:1.5px solid #12240A;margin:10px 0;}"
                + ".s-lbl{font-size:9.5px;font-weight:700;text-transform:uppercase;letter-spacing:1.2px;color:#3B6E1D;}"
                + ".s-tot{font-size:26px;font-weight:800;color:#12240A;margin-top:4px;}"
                + ".footer{margin-top:48px;padding-top:16px;border-top:1px solid #E2ECD9;display:flex;justify-content:space-between;align-items:flex-end;font-size:10.5px;color:#5E7351;}"
                + ".fb{font-size:10px;font-weight:700;letter-spacing:1.2px;color:#3B6E1D;text-transform:uppercase;}"
                + "</style></head><body>"
                + "<div class='top'><div>" + logoHtml + "<div class='biz'>" + bizName + "</div><div class='biz-sub'>" + bizMeta + "</div></div>"
                + "<div style='text-align:right;'><div class='big'>Invoice</div><div class='pill'>● " + status + "</div></div></div>"
                + "<div class='meta'>"
                + "<div style='flex:1.2;'><div class='ml'>Billed To</div><div class='mv'>" + client + "</div>" + (!email.isEmpty() ? "<div class='ms'>" + email + "</div>" : "") + "</div>"
                + "<div style='flex:1;'><div class='ml'>Invoice No</div><div class='mv'>#" + invNo + "</div></div>"
                + "<div style='flex:1;text-align:right;'><div class='ml'>Due Date</div><div class='mv' style='color:" + (isPaid ? "#234512" : "#7A4600") + ";'>" + due + "</div></div>"
                + "</div>"
                + "<table><thead><tr><th>Description</th><th class='amt'>Amount</th></tr></thead><tbody>" + rows + "</tbody></table>"
                + "<div class='sum-wrap'><div class='sum'>"
                + "<div class='s-row'><span>Subtotal</span><span>" + fmt(sym, subtotal) + "</span></div>"
                + taxLine
                + "<div class='s-div'></div>"
                + "<div class='s-lbl'>Total Due</div>"
                + "<div class='s-tot'>" + fmt(sym, total) + "</div>"
                + "</div></div>"
                + "<div class='footer'><div>Thank you for working with <strong>" + bizName + "</strong>.<br>Due date: " + due + "</div><div class='fb'>Invoix · Minimal</div></div>"
                + "</body></html>";
    }

    private static String renderCompact(
            String bizName, String addr, String phone, String taxId,
            String client, String email, String invNo, String due, String status, boolean isPaid,
            List<InvoiceItem> items, String sym, double subtotal, double taxRate, double taxAmt, double total
    ) {
        StringBuilder bizMeta = new StringBuilder();
        if (!addr.isEmpty()) bizMeta.append("<div>").append(esc(addr)).append("</div>");
        if (!phone.isEmpty()) bizMeta.append("<div>TEL: ").append(esc(phone)).append("</div>");
        if (!taxId.isEmpty()) bizMeta.append("<div>TAX: ").append(esc(taxId)).append("</div>");

        StringBuilder rows = new StringBuilder();
        int count = items != null ? items.size() : 0;
        if (items != null) {
            for (InvoiceItem it : items) {
                rows.append("<div class='item'><span>").append(esc(it.getName()))
                        .append("</span><span>").append(fmt(sym, it.getPrice())).append("</span></div>");
            }
        }

        String stBg = isPaid ? "#BCE29F" : "#FCE6B8";
        String stFg = isPaid ? "#12240A" : "#7A4600";
        String taxLine = taxRate > 0
                ? "<div class='kv'><span class='k'>TAX (" + fmtRate(taxRate) + "%)</span><span class='v'>" + fmt(sym, taxAmt) + "</span></div>"
                : "";

        return "<!DOCTYPE html><html><head><meta charset='UTF-8'><style>"
                + "@page{margin:0;} *{box-sizing:border-box;margin:0;padding:0;}"
                + "body{font-family:monospace;background:#F0F4EC;color:#12240A;padding:24px 12px;display:flex;justify-content:center;}"
                + ".ticket{width:100%;max-width:340px;background:#FFFFFF;padding:26px 20px;border-top:5px solid #12240A;border-bottom:5px solid #12240A;box-shadow:0 6px 20px rgba(18,36,10,0.12);}"
                + ".center{text-align:center;}"
                + ".badge{display:inline-block;border:1.5px solid #12240A;padding:3px 10px;font-size:9px;font-weight:700;letter-spacing:1.8px;margin-bottom:8px;}"
                + ".store{font-size:22px;font-weight:900;letter-spacing:0.5px;}"
                + ".sub{font-size:10.5px;color:#3B542D;margin-top:3px;line-height:1.4;}"
                + ".dash{border:0;border-top:1.5px dashed #5D7450;margin:14px 0;}"
                + ".kv{display:flex;justify-content:space-between;font-size:11.5px;margin-bottom:5px;}"
                + ".kv .k{color:#3B542D;} .kv .v{font-weight:700;text-align:right;}"
                + ".sec{display:flex;justify-content:space-between;font-size:10px;font-weight:900;letter-spacing:1px;padding-bottom:6px;border-bottom:1.5px dashed #5D7450;margin-bottom:8px;}"
                + ".item{display:flex;justify-content:space-between;font-size:12.5px;font-weight:700;padding:4px 0;gap:8px;}"
                + ".tot{background:#12240A;color:#E8F6DC;padding:12px 14px;margin:12px 0;display:flex;justify-content:space-between;align-items:center;}"
                + ".tot .l{font-size:12px;font-weight:900;letter-spacing:1.5px;} .tot .a{font-size:18px;font-weight:900;}"
                + ".st{text-align:center;padding:6px 8px;border:1.5px dashed " + stFg + ";background:" + stBg + ";color:" + stFg + ";font-size:11px;font-weight:900;letter-spacing:1px;margin-bottom:12px;}"
                + ".bc{display:flex;justify-content:center;gap:2px;height:36px;margin:10px auto 6px;width:180px;}"
                + ".b{background:#12240A;}"
                + "</style></head><body>"
                + "<div class='ticket'>"
                + "<div class='center'><div class='badge'>CASH / POS RECEIPT</div>"
                + "<div class='store'>" + bizName + "</div>"
                + "<div class='sub'>" + (bizMeta.length() > 0 ? bizMeta : "Compact Retail Receipt") + "</div></div>"
                + "<hr class='dash'>"
                + "<div class='kv'><span class='k'>RECEIPT NO</span><span class='v'>#" + invNo + "</span></div>"
                + "<div class='kv'><span class='k'>DUE DATE</span><span class='v'>" + due + "</span></div>"
                + "<div class='kv'><span class='k'>CUSTOMER</span><span class='v'>" + client + "</span></div>"
                + (!email.isEmpty() ? "<div class='kv'><span class='k'>EMAIL</span><span class='v'>" + email + "</span></div>" : "")
                + "<hr class='dash'>"
                + "<div class='sec'><span>ITEM</span><span>AMOUNT</span></div>"
                + rows
                + "<div style='font-size:10px;color:#496339;margin-top:6px;'>--- End of items (" + count + ") ---</div>"
                + "<hr class='dash'>"
                + "<div class='kv'><span class='k'>SUBTOTAL</span><span class='v'>" + fmt(sym, subtotal) + "</span></div>"
                + taxLine
                + "<div class='tot'><span class='l'>TOTAL</span><span class='a'>" + fmt(sym, total) + "</span></div>"
                + "<div class='st'>STATUS: " + status.toUpperCase(Locale.ROOT) + "</div>"
                + "<div class='center'>"
                + "<div class='bc'>"
                + "<div class='b' style='width:3px'></div><div class='b' style='width:1px'></div><div class='b' style='width:4px'></div><div class='b' style='width:2px'></div>"
                + "<div class='b' style='width:1px'></div><div class='b' style='width:3px'></div><div class='b' style='width:2px'></div><div class='b' style='width:4px'></div>"
                + "<div class='b' style='width:1px'></div><div class='b' style='width:2px'></div><div class='b' style='width:4px'></div><div class='b' style='width:1px'></div>"
                + "<div class='b' style='width:3px'></div><div class='b' style='width:2px'></div><div class='b' style='width:1px'></div><div class='b' style='width:4px'></div>"
                + "<div class='b' style='width:2px'></div><div class='b' style='width:3px'></div><div class='b' style='width:1px'></div><div class='b' style='width:4px'></div>"
                + "</div>"
                + "<div style='font-size:9px;letter-spacing:2px;font-weight:700;'>INV-" + invNo + "</div>"
                + "<div style='font-size:11px;font-weight:900;letter-spacing:1.5px;margin-top:6px;'>* * THANK YOU * *</div>"
                + "<div style='font-size:9px;color:#496339;margin-top:4px;'>Powered by Invoix</div>"
                + "</div></div></body></html>";
    }

    private static String fmt(String sym, double amount) {
        String s = sym != null ? sym : "$";
        Locale loc = "₹".equals(s) ? new Locale("en", "IN") : Locale.US;
        DecimalFormat df = new DecimalFormat(
                "₹".equals(s) ? "#,##,##0.00" : "#,##0.00",
                DecimalFormatSymbols.getInstance(loc)
        );
        return s + df.format(amount);
    }

    private static String fmtRate(double r) {
        return r == (long) r ? String.format(Locale.US, "%d", (long) r) : String.format(Locale.US, "%.1f", r);
    }

    private static String nonEmpty(String s, String fallback) {
        return (s != null && !s.trim().isEmpty()) ? s.trim() : fallback;
    }

    private static String initials(String name) {
        String n = nonEmpty(name, "IX");
        if (n.length() <= 3) return n.toUpperCase(Locale.ROOT);
        String[] parts = n.split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase(Locale.ROOT);
        }
        return n.substring(0, 2).toUpperCase(Locale.ROOT);
    }

    private static String esc(String s) {
        return s == null ? "" : TextUtils.htmlEncode(s);
    }
}

package com.example.invoice;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class LocalDatabaseHelper {
    private static final String PREF_NAME = "InvoixLocalDb";
    private static final String KEY_INVOICES = "local_invoices";
    private static final String KEY_PRODUCTS = "local_products";

    public static String getCurrencySymbol(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("InvoixPrefs", Context.MODE_PRIVATE);
        int pos = prefs.getInt("currencyPosition", 0);
        switch (pos) {
            case 1: return "₹";
            case 2: return "€";
            case 3: return "£";
            case 0:
            default: return "$";
        }
    }

    public static void saveLocalProfile(Context context, String name, String email, String businessName, String taxId, String phone, String address, String logoBase64) {
        saveLocalProfile(context, name, email, "", businessName, taxId, phone, address, logoBase64);
    }

    public static void saveLocalProfile(Context context, String name, String email, String personalPhone, String businessName, String taxId, String phone, String address, String logoBase64) {
        SharedPreferences prefs = context.getSharedPreferences("InvoixPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("businessOwnerName", name)
                .putString("businessOwnerEmail", email)
                .putString("personalPhone", personalPhone)
                .putString("businessName", businessName)
                .putString("businessTaxId", taxId)
                .putString("businessPhone", phone)
                .putString("businessAddress", address)
                .putString("businessLogoBase64", logoBase64)
                .apply();
    }

    public static void saveInvoiceLocally(Context context, Invoice invoice) {
        List<Invoice> invoices = getLocalInvoices(context);
        
        // Generate a local dummy ID if null
        if (invoice.getId() == null || invoice.getId().isEmpty()) {
            invoice.setId("local_" + System.currentTimeMillis());
        }
        
        // Check if invoice already exists, if so update it, otherwise add it
        int index = -1;
        for (int i = 0; i < invoices.size(); i++) {
            if (invoices.get(i).getId().equals(invoice.getId())) {
                index = i;
                break;
            }
        }
        if (index != -1) {
            invoices.set(index, invoice);
        } else {
            invoices.add(0, invoice); // add to top (recent first)
        }

        saveInvoicesList(context, invoices);
    }

    public static List<Invoice> getLocalInvoices(Context context) {
        List<Invoice> list = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String jsonStr = prefs.getString(KEY_INVOICES, null);
        if (jsonStr == null) return list;

        try {
            JSONArray arr = new JSONArray(jsonStr);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Invoice inv = new Invoice();
                inv.setId(obj.optString("id", ""));
                inv.setInvoiceNumber(obj.optString("invoiceNumber", ""));
                inv.setClientName(obj.optString("clientName", ""));
                inv.setClientEmail(obj.optString("clientEmail", ""));
                inv.setDueDate(obj.optString("dueDate", ""));
                inv.setTaxRate(obj.optDouble("taxRate", 0));
                inv.setTotalAmount(obj.optDouble("totalAmount", 0));
                inv.setStatus(obj.optString("status", "Pending"));
                inv.setTemplate(obj.optString("template", "classic"));
                inv.setCreatedAt(obj.optLong("createdAt", System.currentTimeMillis()));
                inv.setBusinessName(obj.optString("businessName", ""));
                inv.setBusinessAddress(obj.optString("businessAddress", ""));
                inv.setBusinessPhone(obj.optString("businessPhone", ""));
                inv.setBusinessTaxId(obj.optString("businessTaxId", ""));
                inv.setBusinessLogoBase64(obj.optString("businessLogoBase64", ""));

                JSONArray itemsArr = obj.optJSONArray("items");
                List<InvoiceItem> items = new ArrayList<>();
                if (itemsArr != null) {
                    for (int j = 0; j < itemsArr.length(); j++) {
                        JSONObject itemObj = itemsArr.getJSONObject(j);
                        items.add(new InvoiceItem(itemObj.optString("name", ""), itemObj.optDouble("price", 0)));
                    }
                }
                inv.setItems(items);
                list.add(inv);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveInvoicesList(Context context, List<Invoice> list) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray();
            for (Invoice inv : list) {
                JSONObject obj = new JSONObject();
                obj.put("id", inv.getId());
                obj.put("invoiceNumber", inv.getInvoiceNumber());
                obj.put("clientName", inv.getClientName());
                obj.put("clientEmail", inv.getClientEmail());
                obj.put("dueDate", inv.getDueDate());
                obj.put("taxRate", inv.getTaxRate());
                obj.put("totalAmount", inv.getTotalAmount());
                obj.put("status", inv.getStatus());
                obj.put("template", inv.getTemplate() != null && !inv.getTemplate().isEmpty() ? inv.getTemplate() : "classic");
                obj.put("createdAt", inv.getCreatedAt());
                obj.put("businessName", inv.getBusinessName() != null ? inv.getBusinessName() : "");
                obj.put("businessAddress", inv.getBusinessAddress() != null ? inv.getBusinessAddress() : "");
                obj.put("businessPhone", inv.getBusinessPhone() != null ? inv.getBusinessPhone() : "");
                obj.put("businessTaxId", inv.getBusinessTaxId() != null ? inv.getBusinessTaxId() : "");
                obj.put("businessLogoBase64", inv.getBusinessLogoBase64() != null ? inv.getBusinessLogoBase64() : "");

                JSONArray itemsArr = new JSONArray();
                for (InvoiceItem item : inv.getItems()) {
                    JSONObject itemObj = new JSONObject();
                    itemObj.put("name", item.getName());
                    itemObj.put("price", item.getPrice());
                    itemsArr.put(itemObj);
                }
                obj.put("items", itemsArr);
                arr.put(obj);
            }
            prefs.edit().putString(KEY_INVOICES, arr.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void updateLocalInvoiceStatus(Context context, String invoiceId, String status) {
        List<Invoice> invoices = getLocalInvoices(context);
        for (Invoice inv : invoices) {
            if (inv.getId().equals(invoiceId)) {
                inv.setStatus(status);
                break;
            }
        }
        saveInvoicesList(context, invoices);
    }

    // ==================== PRODUCTS / INVENTORY ====================

    public static void saveProductLocally(Context context, Product product) {
        List<Product> products = getLocalProducts(context);
        if (product.getId() == null || product.getId().isEmpty()) {
            product.setId("local_prod_" + System.currentTimeMillis());
        }
        int index = -1;
        for (int i = 0; i < products.size(); i++) {
            if (product.getId().equals(products.get(i).getId())) {
                index = i;
                break;
            }
        }
        if (index != -1) {
            products.set(index, product);
        } else {
            products.add(0, product);
        }
        saveProductsList(context, products);
    }

    public static List<Product> getLocalProducts(Context context) {
        List<Product> list = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String jsonStr = prefs.getString(KEY_PRODUCTS, null);
        if (jsonStr == null) return list;
        try {
            JSONArray arr = new JSONArray(jsonStr);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Product p = new Product();
                p.setId(obj.optString("id", ""));
                p.setName(obj.optString("name", ""));
                p.setPrice(obj.optDouble("price", 0));
                p.setStock(obj.optInt("stock", 0));
                p.setCategory(obj.optString("category", ""));
                p.setCreatedAt(obj.optLong("createdAt", System.currentTimeMillis()));
                list.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveProductsList(Context context, List<Product> list) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray();
            for (Product p : list) {
                JSONObject obj = new JSONObject();
                obj.put("id", p.getId());
                obj.put("name", p.getName());
                obj.put("price", p.getPrice());
                obj.put("stock", Math.max(0, p.getStock()));
                obj.put("category", p.getCategory());
                obj.put("createdAt", p.getCreatedAt());
                arr.put(obj);
            }
            prefs.edit().putString(KEY_PRODUCTS, arr.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteProductLocally(Context context, String productId) {
        if (productId == null) return;
        List<Product> products = getLocalProducts(context);
        List<Product> updated = new ArrayList<>();
        for (Product p : products) {
            if (!productId.equals(p.getId())) {
                updated.add(p);
            }
        }
        saveProductsList(context, updated);
    }

    public static void updateLocalProductStock(Context context, String productId, int newStock) {
        if (productId == null) return;
        List<Product> products = getLocalProducts(context);
        for (Product p : products) {
            if (productId.equals(p.getId())) {
                p.setStock(Math.max(0, newStock));
                break;
            }
        }
        saveProductsList(context, products);
    }

    /**
     * Decrements matching product stock safely (never drops below 0).
     * Returns the updated Product if matched, or null if not in catalog.
     */
    public static Product decrementProductStockByName(Context context, String itemName, int qty) {
        if (itemName == null || itemName.trim().isEmpty()) return null;
        String target = itemName.trim().toLowerCase();
        List<Product> products = getLocalProducts(context);
        for (Product p : products) {
            if (p.getName() != null && target.startsWith(p.getName().trim().toLowerCase())) {
                p.setStock(Math.max(0, p.getStock() - Math.max(1, qty)));
                saveProductsList(context, products);
                return p;
            }
        }
        return null;
    }
}

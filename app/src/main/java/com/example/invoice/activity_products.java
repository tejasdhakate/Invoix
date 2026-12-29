package com.example.invoice;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class activity_products extends AppCompatActivity {

    private TextView tvTotalProductsCount, tvOutOfStockCount;
    private TextView tabProdAll, tabProdInStock, tabProdOutOfStock;
    private EditText etSearchProducts;
    private LinearLayout llProductsEmpty, llProductsContainer;
    private Button btnAddProduct;

    private List<Product> allProducts = new ArrayList<>();
    private String currentFilter = "ALL"; // ALL, IN, OUT
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CompatHelper.enableEdgeToEdge(this);
        setContentView(R.layout.activity_products);
        CompatHelper.applySafeInsets(findViewById(R.id.main), false);

        tvTotalProductsCount = findViewById(R.id.tvTotalProductsCount);
        tvOutOfStockCount = findViewById(R.id.tvOutOfStockCount);
        tabProdAll = findViewById(R.id.tabProdAll);
        tabProdInStock = findViewById(R.id.tabProdInStock);
        tabProdOutOfStock = findViewById(R.id.tabProdOutOfStock);
        etSearchProducts = findViewById(R.id.etSearchProducts);
        llProductsEmpty = findViewById(R.id.llProductsEmpty);
        llProductsContainer = findViewById(R.id.llProductsContainer);
        btnAddProduct = findViewById(R.id.btnAddProduct);

        btnAddProduct.setOnClickListener(v -> showProductDialog(null));

        tabProdAll.setOnClickListener(v -> setFilter("ALL"));
        tabProdInStock.setOnClickListener(v -> setFilter("IN"));
        tabProdOutOfStock.setOnClickListener(v -> setFilter("OUT"));

        etSearchProducts.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim().toLowerCase(Locale.ROOT) : "";
                renderProducts();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Bottom Navigation
        findViewById(R.id.llBottomHome).setOnClickListener(v -> {
            Intent intent = new Intent(this, activity_dashboard.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
        findViewById(R.id.llBottomCreate).setOnClickListener(v ->
                startActivity(new Intent(this, activity_create_invoice.class)));
        findViewById(R.id.llBottomSettings).setOnClickListener(v ->
                startActivity(new Intent(this, activity_settings.class)));

        loadProducts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void setFilter(String filter) {
        currentFilter = filter;
        updateFilterPills();
        renderProducts();
    }

    private void updateFilterPills() {
        boolean isNight = (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        int activeText = isNight
                ? android.graphics.Color.WHITE
                : getResources().getColor(R.color.invoix_on_primary, getTheme());
        int inactiveText = isNight
                ? android.graphics.Color.parseColor("#C8D4C2")
                : getResources().getColor(R.color.invoix_text_secondary, getTheme());

        TextView[] tabs = {tabProdAll, tabProdInStock, tabProdOutOfStock};
        String[] keys = {"ALL", "IN", "OUT"};
        for (int i = 0; i < tabs.length; i++) {
            boolean active = keys[i].equals(currentFilter);
            tabs[i].setTextColor(active ? activeText : inactiveText);
            tabs[i].setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
            if (active) {
                tabs[i].setBackgroundResource(R.drawable.transparent_liquid_glass);
            } else {
                tabs[i].setBackgroundColor(Color.TRANSPARENT);
            }
        }
    }

    private void loadProducts() {
        // Show local cache immediately
        allProducts = LocalDatabaseHelper.getLocalProducts(this);
        renderProducts();

        // Sync from Firestore
        FirebaseHelper.getInstance().getProducts(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                List<Product> remote = new ArrayList<>();
                for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                    Product p = doc.toObject(Product.class);
                    if (p != null) {
                        p.setId(doc.getId());
                        remote.add(p);
                    }
                }
                // Merge any unsynced local-only products
                for (Product local : LocalDatabaseHelper.getLocalProducts(this)) {
                    if (local.getId() != null && local.getId().startsWith("local_")) {
                        remote.add(local);
                    }
                }
                allProducts = remote;
                LocalDatabaseHelper.saveProductsList(this, allProducts);
                renderProducts();
            }
        });
    }

    private void renderProducts() {
        int outOfStock = 0;
        for (Product p : allProducts) {
            if (p.getStock() <= 0) outOfStock++;
        }
        tvTotalProductsCount.setText(String.valueOf(allProducts.size()));
        tvOutOfStockCount.setText(String.valueOf(outOfStock));

        llProductsContainer.removeAllViews();
        String currencySymbol = LocalDatabaseHelper.getCurrencySymbol(this);
        int shown = 0;

        for (Product product : allProducts) {
            int stock = Math.max(0, product.getStock());
            if ("IN".equals(currentFilter) && stock <= 0) continue;
            if ("OUT".equals(currentFilter) && stock > 0) continue;

            if (!searchQuery.isEmpty()) {
                String n = product.getName() != null ? product.getName().toLowerCase(Locale.ROOT) : "";
                String c = product.getCategory().toLowerCase(Locale.ROOT);
                if (!n.contains(searchQuery) && !c.contains(searchQuery)) continue;
            }

            shown++;
            View card = getLayoutInflater().inflate(R.layout.item_product, llProductsContainer, false);
            TextView tvName = card.findViewById(R.id.tvProductName);
            TextView tvCategory = card.findViewById(R.id.tvProductCategory);
            TextView tvPrice = card.findViewById(R.id.tvProductPrice);
            TextView tvBadge = card.findViewById(R.id.tvProductStockBadge);
            TextView tvCount = card.findViewById(R.id.tvStockCount);
            TextView btnMinus = card.findViewById(R.id.btnStockMinus);
            TextView btnPlus = card.findViewById(R.id.btnStockPlus);
            View btnEdit = card.findViewById(R.id.btnEditProduct);
            View btnDelete = card.findViewById(R.id.btnDeleteProduct);

            tvName.setText(product.getName());
            String cat = product.getCategory();
            if (cat.isEmpty()) {
                tvCategory.setVisibility(View.GONE);
            } else {
                tvCategory.setVisibility(View.VISIBLE);
                tvCategory.setText(cat);
            }
            tvPrice.setText(String.format(Locale.getDefault(), "%s%.2f", currencySymbol, product.getPrice()));
            tvCount.setText(String.valueOf(stock));

            if (stock > 0) {
                tvBadge.setText("In Stock: " + stock);
                tvBadge.setTextColor(getResources().getColor(R.color.invoix_success_text, getTheme()));
                tvBadge.setBackgroundResource(R.drawable.status_badge_paid);
            } else {
                tvBadge.setText("Out of Stock: 0");
                tvBadge.setTextColor(getResources().getColor(R.color.invoix_pending_text, getTheme()));
                tvBadge.setBackgroundResource(R.drawable.status_badge_pending);
            }

            btnMinus.setOnClickListener(v -> adjustStock(product, Math.max(0, product.getStock() - 1)));
            btnPlus.setOnClickListener(v -> adjustStock(product, product.getStock() + 1));
            btnEdit.setOnClickListener(v -> showProductDialog(product));
            btnDelete.setOnClickListener(v -> confirmDelete(product));

            llProductsContainer.addView(card);
        }

        if (shown > 0) {
            llProductsEmpty.setVisibility(View.GONE);
            llProductsContainer.setVisibility(View.VISIBLE);
        } else {
            llProductsEmpty.setVisibility(View.VISIBLE);
            llProductsContainer.setVisibility(View.GONE);
        }
    }

    private void adjustStock(Product product, int newStock) {
        product.setStock(Math.max(0, newStock));
        LocalDatabaseHelper.updateLocalProductStock(this, product.getId(), product.getStock());
        FirebaseHelper.getInstance().updateProduct(product, task -> {});
        renderProducts();
    }

    private void confirmDelete(Product product) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Remove \"" + product.getName() + "\" from your products list?")
                .setPositiveButton("Delete", (d, w) -> {
                    LocalDatabaseHelper.deleteProductLocally(this, product.getId());
                    FirebaseHelper.getInstance().deleteProduct(product.getId(), task -> {});
                    allProducts.remove(product);
                    Toast.makeText(this, "Product removed", Toast.LENGTH_SHORT).show();
                    renderProducts();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showProductDialog(Product existing) {
        boolean isEdit = existing != null;
        String currencySymbol = LocalDatabaseHelper.getCurrencySymbol(this);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(52, 36, 52, 12);

        EditText etName = new EditText(this);
        etName.setHint("Product Name (e.g., iPhone Charger)");
        if (isEdit) etName.setText(existing.getName());
        layout.addView(etName);

        EditText etPrice = new EditText(this);
        etPrice.setHint("Unit Price (" + currencySymbol + ")");
        etPrice.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        if (isEdit) etPrice.setText(String.valueOf(existing.getPrice()));
        layout.addView(etPrice);

        EditText etStock = new EditText(this);
        etStock.setHint("Stock Quantity (leave blank for 0)");
        etStock.setInputType(InputType.TYPE_CLASS_NUMBER);
        if (isEdit) etStock.setText(String.valueOf(existing.getStock()));
        layout.addView(etStock);

        EditText etCategory = new EditText(this);
        etCategory.setHint("Category (optional, e.g., Electronics)");
        if (isEdit) etCategory.setText(existing.getCategory());
        layout.addView(etCategory);

        new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Edit Product / Stock" : "Add New Product")
                .setView(layout)
                .setPositiveButton(isEdit ? "Save" : "Add Product", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String priceStr = etPrice.getText().toString().trim();
                    String stockStr = etStock.getText().toString().trim();
                    String category = etCategory.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(this, "Please enter a product name", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double price = 0;
                    try {
                        price = priceStr.isEmpty() ? 0 : Double.parseDouble(priceStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int stock = 0;
                    try {
                        stock = stockStr.isEmpty() ? 0 : Math.max(0, Integer.parseInt(stockStr));
                    } catch (NumberFormatException ignored) {
                        stock = 0;
                    }

                    if (isEdit) {
                        existing.setName(name);
                        existing.setPrice(price);
                        existing.setStock(stock);
                        existing.setCategory(category);
                        LocalDatabaseHelper.saveProductLocally(this, existing);
                        FirebaseHelper.getInstance().updateProduct(existing, task -> {});
                        Toast.makeText(this, "Product updated!", Toast.LENGTH_SHORT).show();
                        renderProducts();
                    } else {
                        Product p = new Product(name, price, stock, category);
                        LocalDatabaseHelper.saveProductLocally(this, p);
                        allProducts.add(0, p);
                        renderProducts();
                        FirebaseHelper.getInstance().saveProduct(p, task -> {
                            if (task.isSuccessful() && task.getResult() != null) {
                                LocalDatabaseHelper.deleteProductLocally(this, p.getId());
                                p.setId(task.getResult().getId());
                                LocalDatabaseHelper.saveProductLocally(this, p);
                            }
                        });
                        Toast.makeText(this, stock == 0
                                ? "Added with stock 0 (Out of Stock)"
                                : "Product added (Stock: " + stock + ")", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

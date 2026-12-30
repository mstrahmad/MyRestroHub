package com.smartresto.personal;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RestaurantPosActivity extends AppCompatActivity implements MenuRepository.OnMenuChangeListener, TableRepository.OnTableChangeListener {

    private CardView cardTableSelector;
    private TextView tvSelectedTable;
    private TextView tvPosHeaderSubtitle;
    private EditText etSearchRestoItem;
    private RecyclerView rvCategories;
    private RecyclerView rvRestoItems;
    private TextView tvCurrentCategoryName;
    private LinearLayout layoutCartSummaryClickable;
    private TextView tvCartItemsCount;
    private TextView tvCartGrandTotal;
    private Button btnHoldKOT;
    private Button btnSavePayOrder;

    private List<MockRepository.RestoCategory> categoriesList;
    private List<MockRepository.RestoItem> allItemsList;
    private List<MockRepository.RestoItem> filteredItemsList;

    private CategoryAdapter categoryAdapter;
    private RestoItemAdapter restoItemAdapter;

    private String activeTableKey = "Table 1";
    private String selectedCategoryName = "ALL";
    private String searchQuery = "";

    // Map: tableKey -> List<CartItem>
    private final Map<String, List<MockRepository.CartItem>> tableCartsMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_pos);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#0F5FB8"));

        String intentOrderType = getIntent().getStringExtra("ORDER_TYPE");
        String intentTableName = getIntent().getStringExtra("TABLE_NAME");
        if (intentTableName != null && !intentTableName.isEmpty()) {
            activeTableKey = intentTableName;
        } else if ("PARCEL".equalsIgnoreCase(intentOrderType)) {
            activeTableKey = "📦 PARCEL";
        } else if ("DELIVERY".equalsIgnoreCase(intentOrderType)) {
            activeTableKey = "🛵 DELIVERY";
        }

        initViews();
        initData();
        setupRecyclerViews();
        setupListeners();
        updateHeaderAndCartUI();

        MenuRepository.getInstance().registerListener(this);
        TableRepository.getInstance().registerListener(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        MenuRepository.getInstance().unregisterListener(this);
        TableRepository.getInstance().unregisterListener(this);
    }

    @Override
    public void onTablesChanged() {
        runOnUiThread(this::updateHeaderAndCartUI);
    }

    @Override
    public void onMenuChanged() {
        runOnUiThread(this::refreshMenuFromRepository);
    }

    private void refreshMenuFromRepository() {
        initData();
        if (categoryAdapter != null) {
            categoryAdapter.notifyDataSetChanged();
        }
        filterItems();
        updateHeaderAndCartUI();
    }

    private void initViews() {
        cardTableSelector = findViewById(R.id.cardTableSelector);
        tvSelectedTable = findViewById(R.id.tvSelectedTable);
        tvPosHeaderSubtitle = findViewById(R.id.tvPosHeaderSubtitle);
        etSearchRestoItem = findViewById(R.id.etSearchRestoItem);
        rvCategories = findViewById(R.id.rvCategories);
        rvRestoItems = findViewById(R.id.rvRestoItems);
        tvCurrentCategoryName = findViewById(R.id.tvCurrentCategoryName);
        layoutCartSummaryClickable = findViewById(R.id.layoutCartSummaryClickable);
        tvCartItemsCount = findViewById(R.id.tvCartItemsCount);
        tvCartGrandTotal = findViewById(R.id.tvCartGrandTotal);
        btnHoldKOT = findViewById(R.id.btnHoldKOT);
        btnSavePayOrder = findViewById(R.id.btnSavePayOrder);
    }

    private void initData() {
        categoriesList = MenuRepository.getInstance().getCategories(this);
        allItemsList = MenuRepository.getInstance().getAvailableItemsForPos(this);
        filteredItemsList = new ArrayList<>(allItemsList);
    }

    private void setupRecyclerViews() {
        categoryAdapter = new CategoryAdapter(categoriesList, (category, position) -> {
            selectedCategoryName = category.name;
            if (tvCurrentCategoryName != null) {
                tvCurrentCategoryName.setText(category.name);
            }
            filterItems();
        });
        rvCategories.setLayoutManager(new LinearLayoutManager(this));
        rvCategories.setAdapter(categoryAdapter);

        restoItemAdapter = new RestoItemAdapter(filteredItemsList, getActiveItemQuantities(), new RestoItemAdapter.OnItemQuantityChangeListener() {
            @Override
            public void onItemClick(MockRepository.RestoItem item) {
                addToCart(item);
            }

            @Override
            public void onIncreaseQty(MockRepository.RestoItem item) {
                addToCart(item);
            }

            @Override
            public void onDecreaseQty(MockRepository.RestoItem item) {
                decreaseCartQuantity(item);
            }
        });

        rvRestoItems.setLayoutManager(new GridLayoutManager(this, 2));
        rvRestoItems.setAdapter(restoItemAdapter);
    }

    private void setupListeners() {
        cardTableSelector.setOnClickListener(v -> showTableSelectionDialog());

        etSearchRestoItem.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim() : "";
                filterItems();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        if (layoutCartSummaryClickable != null) {
            layoutCartSummaryClickable.setOnClickListener(v -> showCartPreviewDialog());
        }

        btnHoldKOT.setOnClickListener(v -> {
            List<MockRepository.CartItem> cart = getActiveCart();
            if (cart.isEmpty()) {
                Toast.makeText(this, "Cart is empty!", Toast.LENGTH_SHORT).show();
            } else {
                String orderType = "DINE_IN";
                if ("📦 PARCEL".equalsIgnoreCase(activeTableKey)) {
                    orderType = "PARCEL";
                } else if ("🛵 DELIVERY".equalsIgnoreCase(activeTableKey)) {
                    orderType = "DELIVERY";
                }
                OrderRepository.PosOrder order = OrderRepository.getInstance().createOrUpdateKotOrder(this, activeTableKey, orderType, cart);
                TableRepository.getInstance().updateTableStatus(this, activeTableKey, "RUNNING");
                Toast.makeText(this, "KOT Submitted to Kitchen (" + (order != null ? order.kotNo : "KOT") + ") for " + activeTableKey, Toast.LENGTH_SHORT).show();
            }
        });

        btnSavePayOrder.setOnClickListener(v -> {
            List<MockRepository.CartItem> cart = getActiveCart();
            if (cart.isEmpty()) {
                Toast.makeText(this, "Add items to cart first!", Toast.LENGTH_SHORT).show();
            } else {
                showPaymentDialog();
            }
        });
    }

    private void filterItems() {
        filteredItemsList.clear();
        for (MockRepository.RestoItem item : allItemsList) {
            boolean matchesCategory = "ALL".equalsIgnoreCase(selectedCategoryName) || item.category.equalsIgnoreCase(selectedCategoryName);
            boolean matchesSearch = searchQuery.isEmpty() || item.name.toLowerCase(Locale.ROOT).contains(searchQuery.toLowerCase(Locale.ROOT));
            if (matchesCategory && matchesSearch) {
                filteredItemsList.add(item);
            }
        }
        restoItemAdapter.updateItems(filteredItemsList);
    }

    private List<MockRepository.CartItem> getActiveCart() {
        if (!tableCartsMap.containsKey(activeTableKey) || tableCartsMap.get(activeTableKey) == null) {
            tableCartsMap.put(activeTableKey, new ArrayList<>());
        }
        return tableCartsMap.get(activeTableKey);
    }

    private Map<String, Integer> getActiveItemQuantities() {
        Map<String, Integer> map = new HashMap<>();
        List<MockRepository.CartItem> cart = getActiveCart();
        for (MockRepository.CartItem ci : cart) {
            map.put(ci.item.id, ci.quantity);
        }
        return map;
    }

    private void addToCart(MockRepository.RestoItem item) {
        List<MockRepository.CartItem> cart = getActiveCart();
        boolean found = false;
        for (MockRepository.CartItem ci : cart) {
            if (ci.item.id.equals(item.id)) {
                ci.quantity++;
                found = true;
                break;
            }
        }
        if (!found) {
            cart.add(new MockRepository.CartItem(item, 1));
        }
        updateHeaderAndCartUI();
    }

    private void decreaseCartQuantity(MockRepository.RestoItem item) {
        List<MockRepository.CartItem> cart = getActiveCart();
        for (int i = 0; i < cart.size(); i++) {
            MockRepository.CartItem ci = cart.get(i);
            if (ci.item.id.equals(item.id)) {
                ci.quantity--;
                if (ci.quantity <= 0) {
                    cart.remove(i);
                }
                break;
            }
        }
        updateHeaderAndCartUI();
    }

    private void updateHeaderAndCartUI() {
        if (tvSelectedTable != null) {
            tvSelectedTable.setText(activeTableKey);
        }

        List<MockRepository.CartItem> cart = getActiveCart();
        int totalItemsCount = 0;
        double grandTotal = 0.0;
        for (MockRepository.CartItem ci : cart) {
            totalItemsCount += ci.quantity;
            grandTotal += (ci.item.price * ci.quantity);
        }

        if (tvCartItemsCount != null) {
            tvCartItemsCount.setText(String.format(Locale.getDefault(), "%d Items in Cart 🛒", totalItemsCount));
        }
        if (tvCartGrandTotal != null) {
            tvCartGrandTotal.setText(String.format(Locale.getDefault(), "₹ %.2f", grandTotal));
        }

        if (restoItemAdapter != null) {
            restoItemAdapter.notifyDataSetChanged();
        }
    }

    private void showTableSelectionDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_table_selection);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        MaterialButton btnSelectParcelQuick = dialog.findViewById(R.id.btnSelectParcelQuick);
        MaterialButton btnSelectDeliveryQuick = dialog.findViewById(R.id.btnSelectDeliveryQuick);
        GridLayout gridTables = dialog.findViewById(R.id.gridTables);
        Button btnClose = dialog.findViewById(R.id.btnCloseTableDialog);

        if (btnSelectParcelQuick != null) {
            btnSelectParcelQuick.setOnClickListener(v -> {
                activeTableKey = "📦 PARCEL";
                updateHeaderAndCartUI();
                dialog.dismiss();
            });
        }

        if (btnSelectDeliveryQuick != null) {
            btnSelectDeliveryQuick.setOnClickListener(v -> {
                activeTableKey = "🛵 DELIVERY";
                updateHeaderAndCartUI();
                dialog.dismiss();
            });
        }

        if (gridTables != null) {
            gridTables.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(this);
            List<TableRepository.TableItem> storedTables = TableRepository.getInstance().getTables(this);
            for (TableRepository.TableItem tItem : storedTables) {
                final String tableName = tItem.tableName;
                View card = inflater.inflate(R.layout.item_table_grid_card, gridTables, false);
                TextView tvName = card.findViewById(R.id.tvTableGridName);
                TextView tvStatus = card.findViewById(R.id.tvTableGridStatus);

                tvName.setText(tableName);

                List<MockRepository.CartItem> cart = tableCartsMap.get(tableName);
                OrderRepository.PosOrder activeOrder = OrderRepository.getInstance().getOrderForTable(this, tableName);
                boolean isRunning = (cart != null && !cart.isEmpty()) || activeOrder != null || "RUNNING".equalsIgnoreCase(tItem.status);

                if (isRunning) {
                    tvStatus.setText("Running");
                    tvStatus.setTextColor(Color.parseColor("#991b1b"));
                    GradientDrawable gd = new GradientDrawable();
                    gd.setColor(Color.parseColor("#fee2e2"));
                    gd.setCornerRadius(10);
                    tvStatus.setBackground(gd);
                } else {
                    tvStatus.setText("Available");
                    tvStatus.setTextColor(Color.parseColor("#166534"));
                    GradientDrawable gd = new GradientDrawable();
                    gd.setColor(Color.parseColor("#dcfce7"));
                    gd.setCornerRadius(10);
                    tvStatus.setBackground(gd);
                }

                card.setOnClickListener(v -> {
                    activeTableKey = tableName;
                    updateHeaderAndCartUI();
                    dialog.dismiss();
                });

                gridTables.addView(card);
            }
        }

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void showCartPreviewDialog() {
        List<MockRepository.CartItem> cart = getActiveCart();
        if (cart.isEmpty()) {
            Toast.makeText(this, "Cart is empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_cart_preview);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        LinearLayout llCartItemsContainer = dialog.findViewById(R.id.llCartItemsContainer);
        TextView tvCartDialogGrandTotal = dialog.findViewById(R.id.tvCartDialogGrandTotal);
        View btnClose = dialog.findViewById(R.id.btnCloseCartDialog);

        populateCartDialogRows(dialog, llCartItemsContainer, tvCartDialogGrandTotal);

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void populateCartDialogRows(Dialog dialog, LinearLayout container, TextView tvGrandTotal) {
        if (container == null) return;
        container.removeAllViews();

        List<MockRepository.CartItem> cart = getActiveCart();
        double total = 0.0;
        LayoutInflater inflater = LayoutInflater.from(this);

        for (MockRepository.CartItem ci : cart) {
            total += (ci.item.price * ci.quantity);
            View row = inflater.inflate(R.layout.item_order_row, container, false);
            TextView tvName = row.findViewById(R.id.tvOrderRowName);
            TextView tvStock = row.findViewById(R.id.tvOrderRowCurrentStock);
            EditText etQty = row.findViewById(R.id.etOrderRowQty);

            tvName.setText(ci.item.name);
            tvStock.setText(String.format(Locale.getDefault(), "Price: ₹ %.0f | Subtotal: ₹ %.0f", ci.item.price, ci.item.price * ci.quantity));
            etQty.setText(String.valueOf(ci.quantity));

            etQty.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    try {
                        int newQty = Integer.parseInt(s.toString().trim());
                        if (newQty > 0) {
                            ci.quantity = newQty;
                        } else {
                            cart.remove(ci);
                            populateCartDialogRows(dialog, container, tvGrandTotal);
                        }
                        updateHeaderAndCartUI();
                    } catch (Exception unused) {}
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });

            container.addView(row);
        }

        if (tvGrandTotal != null) {
            tvGrandTotal.setText(String.format(Locale.getDefault(), "₹ %.2f", total));
        }

        if (cart.isEmpty()) {
            dialog.dismiss();
        }
    }

    private void showPaymentDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_resto_payment);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        AutoCompleteTextView etCustomerName = dialog.findViewById(R.id.etRestoCustomerName);
        EditText etCustomerPhone = dialog.findViewById(R.id.etRestoCustomerPhone);
        EditText etCustomerAddress = dialog.findViewById(R.id.etRestoCustomerAddress);
        LinearLayout llPayItemsContainer = dialog.findViewById(R.id.llPayItemsContainer);
        TextView tvPayTotalItems = dialog.findViewById(R.id.tvPayTotalItems);
        TextView tvPayTotalAmount = dialog.findViewById(R.id.tvPayTotalAmount);
        TextView tvPayTotalGst = dialog.findViewById(R.id.tvPayTotalGst);
        EditText etPayDiscount = dialog.findViewById(R.id.etPayDiscount);
        TextView tvPayGrandTotal = dialog.findViewById(R.id.tvPayGrandTotal);

        MaterialButton btnPayCash = dialog.findViewById(R.id.btnPayCash);
        MaterialButton btnPayUpi = dialog.findViewById(R.id.btnPayUpi);
        MaterialButton btnPaySplit = dialog.findViewById(R.id.btnPaySplit);
        MaterialButton btnPayUdhar = dialog.findViewById(R.id.btnPayUdhar);

        Button btnSharePdf = dialog.findViewById(R.id.btnSharePdf);
        Button btnFinalSaveAndPrint = dialog.findViewById(R.id.btnFinalSaveAndPrint);
        TextView btnCancelPayment = dialog.findViewById(R.id.btnCancelPayment);

        if ("🛵 DELIVERY".equalsIgnoreCase(activeTableKey) && etCustomerAddress != null) {
            etCustomerAddress.setVisibility(View.VISIBLE);
        }

        List<MockRepository.CartItem> cart = getActiveCart();
        int itemCount = 0;
        double subtotal = 0.0;

        if (llPayItemsContainer != null) {
            llPayItemsContainer.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(this);
            for (MockRepository.CartItem ci : cart) {
                itemCount += ci.quantity;
                double itemSubtotal = ci.item.price * ci.quantity;
                subtotal += itemSubtotal;

                TextView tvItem = new TextView(this);
                tvItem.setText(String.format(Locale.getDefault(), "• %s  x%d  = ₹ %.0f", ci.item.name, ci.quantity, itemSubtotal));
                tvItem.setTextColor(Color.parseColor("#424242"));
                tvItem.setTextSize(13f);
                tvItem.setPadding(0, 4, 0, 4);
                llPayItemsContainer.addView(tvItem);
            }
        }

        double gst = subtotal * 0.05;
        double grandTotal = subtotal + gst;

        final double finalSubtotal = subtotal;
        final double finalGst = gst;
        final double finalGrandTotal = grandTotal;

        if (tvPayTotalItems != null) tvPayTotalItems.setText(String.valueOf(itemCount));
        if (tvPayTotalAmount != null) tvPayTotalAmount.setText(String.format(Locale.getDefault(), "₹ %.2f", finalSubtotal));
        if (tvPayTotalGst != null) tvPayTotalGst.setText(String.format(Locale.getDefault(), "₹ %.2f", finalGst));
        if (tvPayGrandTotal != null) tvPayGrandTotal.setText(String.format(Locale.getDefault(), "₹ %.2f", finalGrandTotal));

        final String[] selectedPaymentMode = new String[]{"CASH"};

        if (btnPayCash != null) {
            btnPayCash.setOnClickListener(v -> selectedPaymentMode[0] = "CASH");
        }
        if (btnPayUpi != null) {
            btnPayUpi.setOnClickListener(v -> selectedPaymentMode[0] = "UPI");
        }
        if (btnPayUdhar != null) {
            btnPayUdhar.setOnClickListener(v -> selectedPaymentMode[0] = "UDHAR");
        }
        if (btnPaySplit != null) {
            btnPaySplit.setOnClickListener(v -> selectedPaymentMode[0] = "SPLIT");
        }

        if (btnSharePdf != null) {
            btnSharePdf.setOnClickListener(v ->
                Toast.makeText(RestaurantPosActivity.this, "Bill PDF generated locally!", Toast.LENGTH_SHORT).show()
            );
        }

        if (btnFinalSaveAndPrint != null) {
            btnFinalSaveAndPrint.setOnClickListener(v -> {
                String customerName = etCustomerName != null && etCustomerName.getText() != null ? etCustomerName.getText().toString().trim() : "";
                String customerPhone = etCustomerPhone != null && etCustomerPhone.getText() != null ? etCustomerPhone.getText().toString().trim() : "";
                int invoiceNo = (int) (1000 + (Math.random() * 9000));
                String invStr = "INV-" + invoiceNo;

                Toast.makeText(RestaurantPosActivity.this, String.format(Locale.getDefault(), "Bill Saved! Invoice #%s • ₹ %.2f", invStr, finalGrandTotal), Toast.LENGTH_LONG).show();

                String orderType = "DINE_IN";
                if ("📦 PARCEL".equalsIgnoreCase(activeTableKey)) {
                    orderType = "PARCEL";
                } else if ("🛵 DELIVERY".equalsIgnoreCase(activeTableKey)) {
                    orderType = "DELIVERY";
                }
                OrderRepository.PosOrder newOrder = OrderRepository.getInstance().createOrUpdateKotOrder(RestaurantPosActivity.this, activeTableKey, orderType, getActiveCart());
                com.smartresto.personal.network.LanSyncEngine.getInstance().broadcastKotCreated(RestaurantPosActivity.this, newOrder);

                List<OrderRepository.OrderItem> invItems = new ArrayList<>();
                for (MockRepository.CartItem ci : getActiveCart()) {
                    invItems.add(new OrderRepository.OrderItem(ci.item.id, ci.item.name, ci.quantity, ci.item.price, ci.note));
                }

                OrderRepository.BillInvoice invoice = new OrderRepository.BillInvoice(
                        invStr,
                        activeTableKey,
                        orderType,
                        customerName,
                        customerPhone,
                        invItems,
                        finalSubtotal,
                        0.0,
                        finalGst,
                        finalGrandTotal,
                        selectedPaymentMode[0],
                        "UDHAR".equalsIgnoreCase(selectedPaymentMode[0]) ? "DUE" : "PAID"
                );
                OrderRepository.getInstance().addInvoice(RestaurantPosActivity.this, invoice);

                FinanceRepository.getInstance().recordPosBillCheckout(
                        RestaurantPosActivity.this,
                        customerName,
                        customerPhone,
                        finalGrandTotal,
                        selectedPaymentMode[0],
                        invStr
                );

                InventoryRepository.getInstance().deductStockForPosBill(RestaurantPosActivity.this, invItems);

                getActiveCart().clear();
                updateHeaderAndCartUI();
                dialog.dismiss();
            });
        }

        if (btnCancelPayment != null) {
            btnCancelPayment.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }
}
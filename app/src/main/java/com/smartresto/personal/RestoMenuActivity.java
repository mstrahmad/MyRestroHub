package com.smartresto.personal;

import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RestoMenuActivity extends AppCompatActivity implements MenuRepository.OnMenuChangeListener {

    private Toolbar toolbarRestoMenu;
    private EditText etSearchRestoMenu;
    private LinearLayout categoryChipGroup;
    private RecyclerView rvRestoMenu;
    private ExtendedFloatingActionButton fabAddRestoItem;

    private RestoMenuAdapter menuAdapter;
    private List<MockRepository.RestoCategory> categoriesList = new ArrayList<>();
    private List<MockRepository.RestoItem> allItemsList = new ArrayList<>();
    private List<MockRepository.RestoItem> filteredItemsList = new ArrayList<>();

    private String selectedCategory = "ALL";
    private String searchQuery = "";

    // For photo picker inside dialog
    private ImageView currentDialogPhotoView;
    private String currentSelectedPhotoUri = null;
    private ActivityResultLauncher<String> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resto_menu);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupPhotoPickerLauncher();
        setupToolbar();
        setupRecyclerView();
        setupListeners();

        MenuRepository.getInstance().registerListener(this);
        refreshData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        MenuRepository.getInstance().unregisterListener(this);
    }

    @Override
    public void onMenuChanged() {
        runOnUiThread(this::refreshData);
    }

    private void initViews() {
        toolbarRestoMenu = findViewById(R.id.toolbarRestoMenu);
        etSearchRestoMenu = findViewById(R.id.etSearchRestoMenu);
        categoryChipGroup = findViewById(R.id.categoryChipGroup);
        rvRestoMenu = findViewById(R.id.rvRestoMenu);
        fabAddRestoItem = findViewById(R.id.fabAddRestoItem);
    }

    private void setupPhotoPickerLauncher() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        currentSelectedPhotoUri = uri.toString();
                        if (currentDialogPhotoView != null) {
                            currentDialogPhotoView.setImageURI(uri);
                        }
                    }
                }
        );
    }

    private void setupToolbar() {
        if (toolbarRestoMenu != null) {
            setSupportActionBar(toolbarRestoMenu);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Restaurant Menu");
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

    private void setupRecyclerView() {
        menuAdapter = new RestoMenuAdapter(filteredItemsList, new RestoMenuAdapter.OnMenuManageListener() {
            @Override
            public void onEditItem(MockRepository.RestoItem item) {
                showAddOrEditItemDialog(item);
            }

            @Override
            public void onDeleteItem(MockRepository.RestoItem item) {
                confirmDeleteItem(item);
            }

            @Override
            public void onToggleStock(MockRepository.RestoItem item, boolean inStock) {
                MenuRepository.getInstance().toggleItemStock(RestoMenuActivity.this, item.id, inStock);
            }
        });
        rvRestoMenu.setLayoutManager(new LinearLayoutManager(this));
        rvRestoMenu.setAdapter(menuAdapter);
    }

    private void setupListeners() {
        etSearchRestoMenu.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim() : "";
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        fabAddRestoItem.setOnClickListener(v -> showAddOrEditItemDialog(null));
    }

    private void refreshData() {
        categoriesList = MenuRepository.getInstance().getCategories(this);
        allItemsList = MenuRepository.getInstance().getAllItems(this);
        populateCategoryChips();
        applyFilters();
    }

    private void populateCategoryChips() {
        if (categoryChipGroup == null) return;
        categoryChipGroup.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);
        for (MockRepository.RestoCategory cat : categoriesList) {
            TextView chip = new TextView(this);
            chip.setText(cat.name);
            chip.setTextSize(13f);
            chip.setPadding(28, 14, 28, 14);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(0, 0, 12, 0);
            chip.setLayoutParams(lp);

            if (cat.name.equalsIgnoreCase(selectedCategory)) {
                chip.setBackgroundResource(R.drawable.bg_pos_save_button);
                chip.setTextColor(Color.WHITE);
            } else {
                chip.setBackgroundResource(R.drawable.bg_pos_search_input);
                chip.setTextColor(Color.parseColor("#475569"));
            }

            chip.setOnClickListener(v -> {
                selectedCategory = cat.name;
                populateCategoryChips();
                applyFilters();
            });

            if (!"ALL".equalsIgnoreCase(cat.name)) {
                chip.setOnLongClickListener(v -> {
                    showCategoryOptionsDialog(cat);
                    return true;
                });
            }

            categoryChipGroup.addView(chip);
        }

        // "+ Add Category" button
        TextView addChip = new TextView(this);
        addChip.setText("+ Add Category");
        addChip.setTextSize(13f);
        addChip.setTextColor(Color.parseColor("#1565C0"));
        addChip.setPadding(28, 14, 28, 14);
        addChip.setBackgroundResource(R.drawable.bg_pos_section_header);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(0, 0, 12, 0);
        addChip.setLayoutParams(lp);

        addChip.setOnClickListener(v -> showAddCategoryDialog());
        categoryChipGroup.addView(addChip);
    }

    private void applyFilters() {
        filteredItemsList.clear();
        for (MockRepository.RestoItem item : allItemsList) {
            boolean matchesCat = "ALL".equalsIgnoreCase(selectedCategory) || item.category.equalsIgnoreCase(selectedCategory);
            boolean matchesSearch = searchQuery.isEmpty() || item.name.toLowerCase(Locale.ROOT).contains(searchQuery.toLowerCase(Locale.ROOT));
            if (matchesCat && matchesSearch) {
                filteredItemsList.add(item);
            }
        }
        menuAdapter.updateItems(filteredItemsList);
    }

    private void showAddCategoryDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_category);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        EditText etNewCategoryName = dialog.findViewById(R.id.etNewCategoryName);
        Button btnCreateCategory = dialog.findViewById(R.id.btnCreateCategory);

        btnCreateCategory.setOnClickListener(v -> {
            String name = etNewCategoryName.getText() != null ? etNewCategoryName.getText().toString().trim() : "";
            if (name.isEmpty()) {
                etNewCategoryName.setError("Enter category name!");
                return;
            }
            MenuRepository.getInstance().addCategory(this, name);
            Toast.makeText(this, "Category '" + name + "' added!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showCategoryOptionsDialog(MockRepository.RestoCategory category) {
        new AlertDialog.Builder(this)
                .setTitle("Category: " + category.name)
                .setItems(new String[]{"Delete Category"}, (dialog, which) -> {
                    boolean deleted = MenuRepository.getInstance().deleteCategory(this, category.name);
                    if (deleted) {
                        if (selectedCategory.equalsIgnoreCase(category.name)) {
                            selectedCategory = "ALL";
                        }
                        Toast.makeText(this, "Category deleted", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Cannot delete category containing items!", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddOrEditItemDialog(MockRepository.RestoItem existingItem) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_resto_add_item);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvTitle = dialog.findViewById(R.id.tvRestoDialogTitle);
        currentDialogPhotoView = dialog.findViewById(R.id.ivRestoItemPhoto);
        Button btnChangePhoto = dialog.findViewById(R.id.btnRestoChangePhoto);

        EditText etName = dialog.findViewById(R.id.etRestoItemName);
        EditText etCategory = dialog.findViewById(R.id.etRestoItemCategory);
        RadioGroup rgDietary = dialog.findViewById(R.id.rgDietary);
        RadioButton rbVeg = dialog.findViewById(R.id.rbVeg);
        RadioButton rbNonVeg = dialog.findViewById(R.id.rbNonVeg);
        EditText etDesc = dialog.findViewById(R.id.etItemDescription);
        EditText etCostPrice = dialog.findViewById(R.id.etNewItemPurchasePrice);
        EditText etPrice = dialog.findViewById(R.id.etRestoItemPrice);
        EditText etStock = dialog.findViewById(R.id.etNewItemQty);
        androidx.appcompat.widget.SwitchCompat switchInStock = dialog.findViewById(R.id.switchInStock);
        Button btnSave = dialog.findViewById(R.id.btnRestoSaveItem);

        currentSelectedPhotoUri = existingItem != null ? existingItem.imageUrl : null;

        if (existingItem != null) {
            tvTitle.setText("Edit Menu Item");
            etName.setText(existingItem.name);
            etCategory.setText(existingItem.category);
            etPrice.setText(String.valueOf(existingItem.price));
            etCostPrice.setText(String.valueOf(existingItem.costPrice));
            etStock.setText(String.valueOf((int) existingItem.stockQty));
            etDesc.setText(existingItem.description);

            if (existingItem.isVeg) rbVeg.setChecked(true);
            else rbNonVeg.setChecked(true);

            switchInStock.setChecked(existingItem.inStock);

            if (existingItem.imageUrl != null && !existingItem.imageUrl.isEmpty()) {
                try {
                    currentDialogPhotoView.setImageURI(Uri.parse(existingItem.imageUrl));
                } catch (Exception unused) {}
            }
        } else {
            tvTitle.setText("Add Menu Item");
            etCategory.setText(selectedCategory.equalsIgnoreCase("ALL") ? "Main Course" : selectedCategory);
            etPrice.setText("150");
            etCostPrice.setText("60");
            etStock.setText("50");
        }

        btnChangePhoto.setOnClickListener(v -> showImagePickerDialog());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String category = etCategory.getText() != null ? etCategory.getText().toString().trim() : "";
            String priceStr = etPrice.getText() != null ? etPrice.getText().toString().trim() : "0";
            String costStr = etCostPrice.getText() != null ? etCostPrice.getText().toString().trim() : "0";
            String stockStr = etStock.getText() != null ? etStock.getText().toString().trim() : "50";
            String desc = etDesc.getText() != null ? etDesc.getText().toString().trim() : "";

            if (name.isEmpty()) {
                etName.setError("Item name required!");
                return;
            }
            if (category.isEmpty()) {
                category = "Main Course";
            }

            double price = 0.0;
            double cost = 0.0;
            double stock = 50.0;
            try { price = Double.parseDouble(priceStr); } catch (Exception unused) {}
            try { cost = Double.parseDouble(costStr); } catch (Exception unused) {}
            try { stock = Double.parseDouble(stockStr); } catch (Exception unused) {}

            boolean isVeg = rbVeg.isChecked();
            boolean inStock = switchInStock.isChecked();

            if (existingItem != null) {
                existingItem.name = name;
                existingItem.category = category;
                existingItem.price = price;
                existingItem.costPrice = cost;
                existingItem.stockQty = stock;
                existingItem.description = desc;
                existingItem.isVeg = isVeg;
                existingItem.inStock = inStock;
                existingItem.imageUrl = currentSelectedPhotoUri;

                MenuRepository.getInstance().updateItem(this, existingItem);
                Toast.makeText(this, "Item updated!", Toast.LENGTH_SHORT).show();
            } else {
                MockRepository.RestoItem newItem = new MockRepository.RestoItem(
                        null, name, category, price, currentSelectedPhotoUri
                );
                newItem.costPrice = cost;
                newItem.stockQty = stock;
                newItem.description = desc;
                newItem.isVeg = isVeg;
                newItem.inStock = inStock;

                MenuRepository.getInstance().addItem(this, newItem);
                Toast.makeText(this, "Item added to menu!", Toast.LENGTH_SHORT).show();
            }

            dialog.dismiss();
        });

        dialog.show();
    }

    private void showImagePickerDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_smart_image_search);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        Button btnPickFromGallery = dialog.findViewById(R.id.btnPickFromGallery);
        Button btnClose = dialog.findViewById(R.id.btnCloseSearch);

        btnPickFromGallery.setOnClickListener(v -> {
            imagePickerLauncher.launch("image/*");
            dialog.dismiss();
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void confirmDeleteItem(MockRepository.RestoItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Item")
                .setMessage("Are you sure you want to delete '" + item.name + "' from the menu?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    MenuRepository.getInstance().deleteItem(this, item.id);
                    Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
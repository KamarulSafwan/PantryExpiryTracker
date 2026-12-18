package com.kama.pantryexpirytracker;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Function 2 (Add Item) and Function 3 (Update Item) share this screen. */
public class AddEditItemActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "item_id";

    private DatabaseHelper db;
    private TextInputEditText etName, etQty, etUnit, etExpiry;
    private TextInputLayout tilName, tilQty, tilExpiry;
    private Spinner spCategory, spStorage;
    private List<Long> categoryIds = new ArrayList<>();
    private long itemId = -1;
    private String expiryIso = null;   // YYYY-MM-DD

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);
        Ui.applyInsets(this);
        setSupportActionBar(findViewById(R.id.toolbar));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = new DatabaseHelper(this);
        etName = findViewById(R.id.etName);
        etQty = findViewById(R.id.etQty);
        etUnit = findViewById(R.id.etUnit);
        etExpiry = findViewById(R.id.etExpiry);
        tilName = findViewById(R.id.tilName);
        tilQty = findViewById(R.id.tilQty);
        tilExpiry = findViewById(R.id.tilExpiry);
        spCategory = findViewById(R.id.spCategory);
        spStorage = findViewById(R.id.spStorage);

        loadCategories();
        etExpiry.setOnClickListener(v -> showDatePicker());

        itemId = getIntent().getLongExtra(EXTRA_ITEM_ID, -1);
        if (itemId != -1) {
            getSupportActionBar().setTitle("Edit Item ✏️");
            fillForm(db.getItem(itemId));
        } else {
            getSupportActionBar().setTitle("Add Item 🌸");
        }

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void loadCategories() {
        List<String> names = new ArrayList<>();
        categoryIds.clear();
        try (Cursor c = db.getReadableDatabase().query("categories",
                new String[]{"category_id", "name"}, null, null, null, null, "name COLLATE NOCASE ASC")) {
            while (c.moveToNext()) {
                categoryIds.add(c.getLong(0));
                names.add(c.getString(1));
            }
        }
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));
    }

    private void fillForm(Item item) {
        if (item == null) { finish(); return; }
        etName.setText(item.name);
        etQty.setText(String.valueOf(item.quantity));
        etUnit.setText(item.unit);
        expiryIso = item.expiryDate;
        etExpiry.setText(expiryIso);
        for (int i = 0; i < categoryIds.size(); i++) {
            if (categoryIds.get(i) == item.categoryId) { spCategory.setSelection(i); break; }
        }
        String[] storages = getResources().getStringArray(R.array.storage_options);
        for (int i = 0; i < storages.length; i++) {
            if (storages[i].equals(item.storage)) { spStorage.setSelection(i); break; }
        }
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        int y = cal.get(Calendar.YEAR), m = cal.get(Calendar.MONTH), d = cal.get(Calendar.DAY_OF_MONTH);
        if (expiryIso != null) {
            String[] p = expiryIso.split("-");
            y = Integer.parseInt(p[0]);
            m = Integer.parseInt(p[1]) - 1;
            d = Integer.parseInt(p[2]);
        }
        new DatePickerDialog(this, (view, year, month, day) -> {
            expiryIso = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
            etExpiry.setText(expiryIso);
            tilExpiry.setError(null);
        }, y, m, d).show();
    }

    private void save() {
        tilName.setError(null);
        tilQty.setError(null);
        tilExpiry.setError(null);

        String name = String.valueOf(etName.getText()).trim();
        String qtyStr = String.valueOf(etQty.getText()).trim();
        boolean ok = true;

        if (name.isEmpty()) { tilName.setError("Please enter the item name"); ok = false; }

        int qty = 0;
        try { qty = Integer.parseInt(qtyStr); } catch (NumberFormatException ignored) { }
        if (qty < 1) { tilQty.setError("Quantity must be 1 or more"); ok = false; }

        if (expiryIso == null) { tilExpiry.setError("Please choose the expiry date"); ok = false; }

        if (categoryIds.isEmpty()) {
            Ui.toast(this, "No categories found in database");
            ok = false;
        }
        if (!ok) return;

        Item item = new Item();
        item.id = itemId;
        item.categoryId = categoryIds.get(spCategory.getSelectedItemPosition());
        item.name = name;
        item.quantity = qty;
        item.unit = String.valueOf(etUnit.getText()).trim();
        item.storage = spStorage.getSelectedItem().toString();
        item.expiryDate = expiryIso;

        if (itemId == -1) {
            db.insertItem(item);
            Ui.toast(this, "Item added 🌸");
        } else {
            db.updateItem(item);
            Ui.toast(this, "Item updated");
        }
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
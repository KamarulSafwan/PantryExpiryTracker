package com.kama.pantryexpirytracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "pantry.db";
    private static final int DB_VERSION = 2;

    private static final String ITEM_SELECT =
            "SELECT i.item_id, i.category_id, c.name, i.name, i.quantity, i.unit, i.storage, " +
                    "i.expiry_date, i.status, " +
                    "CAST(ROUND(julianday(i.expiry_date) - julianday(date('now','localtime'))) AS INTEGER) AS days_left " +
                    "FROM items i JOIN categories c ON c.category_id = i.category_id ";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE categories (" +
                "category_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL UNIQUE)");

        db.execSQL("CREATE TABLE items (" +
                "item_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "category_id INTEGER NOT NULL, " +
                "name TEXT NOT NULL, " +
                "quantity INTEGER NOT NULL DEFAULT 1 CHECK (quantity >= 0), " +
                "unit TEXT, " +
                "storage TEXT NOT NULL DEFAULT 'Pantry' CHECK (storage IN ('Fridge','Freezer','Pantry')), " +
                "expiry_date TEXT NOT NULL, " +
                "status TEXT NOT NULL DEFAULT 'IN_STOCK' CHECK (status IN ('IN_STOCK','USED','DISCARDED')), " +
                "added_at TEXT NOT NULL DEFAULT (datetime('now','localtime')), " +
                "FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE RESTRICT)");

        String[] defaults = {"Dairy", "Meat", "Seafood", "Vegetable", "Fruit",
                "Bakery", "Frozen", "Snack", "Drinks", "Others"};
        for (String name : defaults) {
            ContentValues cv = new ContentValues();
            cv.put("name", name);
            db.insert("categories", null, cv);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS items");
        db.execSQL("DROP TABLE IF EXISTS categories");
        onCreate(db);
    }

    // =================== ITEMS ===================

    private List<Item> readItems(Cursor c) {
        List<Item> list = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                Item i = new Item();
                i.id = c.getLong(0);
                i.categoryId = c.getLong(1);
                i.categoryName = c.getString(2);
                i.name = c.getString(3);
                i.quantity = c.getInt(4);
                i.unit = c.getString(5);
                i.storage = c.getString(6);
                i.expiryDate = c.getString(7);
                i.status = c.getString(8);
                i.daysLeft = c.getInt(9);
                list.add(i);
            }
        } finally {
            c.close();
        }
        return list;
    }

    public List<Item> getPantryItems() {
        Cursor c = getReadableDatabase().rawQuery(
                ITEM_SELECT + "WHERE i.status = ? ORDER BY i.expiry_date ASC, i.name ASC",
                new String[]{"IN_STOCK"});
        return readItems(c);
    }

    public int countExpiring(int days) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM items WHERE status = ? " +
                        "AND julianday(expiry_date) - julianday(date('now','localtime')) <= CAST(? AS INTEGER)",
                new String[]{"IN_STOCK", String.valueOf(days)})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public Item getItem(long id) {
        List<Item> list = readItems(getReadableDatabase().rawQuery(
                ITEM_SELECT + "WHERE i.item_id = ?", new String[]{String.valueOf(id)}));
        return list.isEmpty() ? null : list.get(0);
    }

    private ContentValues itemValues(Item item) {
        ContentValues cv = new ContentValues();
        cv.put("category_id", item.categoryId);
        cv.put("name", item.name);
        cv.put("quantity", item.quantity);
        cv.put("unit", item.unit);
        cv.put("storage", item.storage);
        cv.put("expiry_date", item.expiryDate);
        return cv;
    }

    public long insertItem(Item item) {
        return getWritableDatabase().insert("items", null, itemValues(item));
    }

    public int updateItem(Item item) {
        return getWritableDatabase().update("items", itemValues(item),
                "item_id = ?", new String[]{String.valueOf(item.id)});
    }

    public int deleteItem(long id) {
        return getWritableDatabase().delete("items", "item_id = ?", new String[]{String.valueOf(id)});
    }
}
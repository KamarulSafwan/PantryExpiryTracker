package com.kama.pantryexpirytracker;

import android.app.Activity;
import android.content.Intent;

public class ItemActions {
    public static void show(Activity a, DatabaseHelper db, Item item, Runnable onChanged) {
        a.startActivity(new Intent(a, AddEditItemActivity.class)
                .putExtra(AddEditItemActivity.EXTRA_ITEM_ID, item.id));
    }
}
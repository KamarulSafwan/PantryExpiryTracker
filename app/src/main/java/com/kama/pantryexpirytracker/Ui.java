package com.kama.pantryexpirytracker;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.kama.pantryexpirytracker.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Small helpers shared by all screens. */
public class Ui {

    public static void toast(Context c, String msg) {
        Toast.makeText(c, msg, Toast.LENGTH_SHORT).show();
    }

    public static void confirm(Context c, String title, String msg, Runnable onYes) {
        new MaterialAlertDialogBuilder(c)
                .setTitle(title)
                .setMessage(msg)
                .setPositiveButton("Yes", (d, w) -> onYes.run())
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** Bottom navigation: the 4 main screens replace each other; Back returns to the Home screen. */
    public static void setupNav(Activity a, BottomNavigationView nav, int selectedId) {
        nav.setSelectedItemId(selectedId);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedId) return true;
            Class<?> target = id == R.id.nav_pantry ? MainActivity.class
                    : id == R.id.nav_expiring ? ExpiringActivity.class
                    : id == R.id.nav_shopping ? ShoppingListActivity.class
                    : CategoriesActivity.class;
            a.startActivity(new Intent(a, target));
            a.finish();
            a.overridePendingTransition(0, 0);
            return false;
        });
    }

    /**
     * Newer Android versions draw the app behind the status bar. This pushes the pink header down by the
     * status-bar height so the back button and title can be seen and tapped. Call right after setContentView().
     */
    public static void applyInsets(Activity a) {
        ViewGroup content = a.findViewById(android.R.id.content);
        View root = content.getChildAt(0);
        View header = root;
        if (root instanceof ScrollView) {                      // Home page
            header = ((ViewGroup) ((ScrollView) root).getChildAt(0)).getChildAt(0);
        } else if (root instanceof LinearLayout) {             // all other pages
            header = ((ViewGroup) root).getChildAt(0);
        }
        final View h = header;
        final int top = h.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(h, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(v.getPaddingLeft(), top + bars.top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
        ViewCompat.requestApplyInsets(h);
    }
}

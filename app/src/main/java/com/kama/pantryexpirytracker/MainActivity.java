package com.kama.pantryexpirytracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kama.pantryexpirytracker.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/** Function 1: View Pantry. */
public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private ItemAdapter adapter;
    private TextView tvSummary, tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Ui.applyInsets(this);
        setSupportActionBar(findViewById(R.id.toolbar));
        getSupportActionBar().setTitle("My Pantry 🥫");

        db = new DatabaseHelper(this);
        tvSummary = findViewById(R.id.tvSummary);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvSummary.setVisibility(View.VISIBLE);
        tvEmpty.setText("Your pantry is empty 🌸\nTap + to add your first item.");

        adapter = new ItemAdapter(item -> ItemActions.show(this, db, item, this::load));
        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> startActivity(new Intent(this, AddEditItemActivity.class)));

    }

    @Override
    protected void onResume() {
        super.onResume();
        load();   // refresh after returning from any other screen
    }

    private void load() {
        List<Item> items = db.getPantryItems();
        adapter.setItems(items);
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        tvSummary.setText(items.size() + " item(s) in stock  ·  "
                + db.countExpiring(Item.EXPIRING_SOON_DAYS) + " expired / expiring soon");
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
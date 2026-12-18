package com.kama.pantryexpirytracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.kama.pantryexpirytracker.R;

import java.util.ArrayList;
import java.util.List;

/** Used by both View Pantry and View Expiring Soon. */
public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.VH> {

    public interface OnItemClick { void onClick(Item item); }

    private List<Item> items = new ArrayList<>();
    private final OnItemClick listener;

    public ItemAdapter(OnItemClick listener) { this.listener = listener; }

    public void setItems(List<Item> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pantry, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Item item = items.get(position);
        int d = item.daysLeft;

        int colorRes;
        String when;
        if (d < 0) {
            colorRes = R.color.expired;                       // red
            when = "Expired " + (-d) + (d == -1 ? " day ago" : " days ago");
        } else if (d <= Item.EXPIRING_SOON_DAYS) {
            colorRes = R.color.soon;                          // orange
            when = d == 0 ? "Expires today" : d + (d == 1 ? " day left" : " days left");
        } else {
            colorRes = R.color.fresh;                         // green
            when = d + " days left";
        }
        int color = ContextCompat.getColor(h.itemView.getContext(), colorRes);

        String emoji = "Fridge".equals(item.storage) ? "🧊" : "Freezer".equals(item.storage) ? "❄️" : "🥫";
        String unit = (item.unit == null || item.unit.isEmpty()) ? "" : " " + item.unit;

        h.tvName.setText(item.name);
        h.tvInfo.setText(item.categoryName + " · " + item.quantity + unit + " · " + emoji + " " + item.storage);
        h.tvExpiry.setText(item.expiryDate + "  ·  " + when);
        h.tvExpiry.setTextColor(color);
        h.indicator.setBackgroundColor(color);
        h.itemView.setOnClickListener(v -> listener.onClick(item));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvInfo, tvExpiry;
        View indicator;

        VH(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvInfo = v.findViewById(R.id.tvInfo);
            tvExpiry = v.findViewById(R.id.tvExpiry);
            indicator = v.findViewById(R.id.indicator);
        }
    }
}

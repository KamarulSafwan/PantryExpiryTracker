package com.kama.pantryexpirytracker;

public class Item {
    /** Items expiring within this many days are shown in orange / "Expiring Soon". */
    public static final int EXPIRING_SOON_DAYS = 3;

    public long id;
    public long categoryId;
    public String categoryName;
    public String name;
    public int quantity;
    public String unit;
    public String storage;
    public String expiryDate;   // YYYY-MM-DD
    public String status;       // IN_STOCK / USED / DISCARDED
    public int daysLeft;        // calculated in SQL (negative = already expired)
}

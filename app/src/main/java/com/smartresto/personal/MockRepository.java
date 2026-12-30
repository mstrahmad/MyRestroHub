package com.smartresto.personal;

import java.util.ArrayList;
import java.util.List;

public class MockRepository {

    public static class LiveTableItem {
        public String tableName;
        public String status;
        public String statusColorHex;
        public String statusBgHex;
        public String itemsSummary;
        public String amount;

        public LiveTableItem(String tableName, String status, String statusColorHex, String statusBgHex, String itemsSummary, String amount) {
            this.tableName = tableName;
            this.status = status;
            this.statusColorHex = statusColorHex;
            this.statusBgHex = statusBgHex;
            this.itemsSummary = itemsSummary;
            this.amount = amount;
        }
    }

    public static class BestsellerItem {
        public String rankAndName;
        public String countSoldText;
        public String totalRevenue;

        public BestsellerItem(String rankAndName, String countSoldText, String totalRevenue) {
            this.rankAndName = rankAndName;
            this.countSoldText = countSoldText;
            this.totalRevenue = totalRevenue;
        }
    }

    public static class RestoCategory {
        public String id;
        public String name;

        public RestoCategory(String id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public static class RestoItem {
        public String id;
        public String name;
        public String category;
        public double price;
        public double costPrice;
        public double stockQty;
        public double lowStockLimit;
        public String description;
        public String imageUrl;
        public boolean isVeg;
        public boolean inStock;
        public boolean showOnline;
        public String specialTag;

        public RestoItem(String id, String name, String category, double price, String imageUrl) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.costPrice = price * 0.4;
            this.stockQty = 50.0;
            this.lowStockLimit = 5.0;
            this.description = "";
            this.imageUrl = imageUrl;
            this.isVeg = true;
            this.inStock = true;
            this.showOnline = true;
            this.specialTag = "None";
        }
    }

    public static class CartItem {
        public RestoItem item;
        public int quantity;
        public String note;

        public CartItem(RestoItem item, int quantity) {
            this.item = item;
            this.quantity = quantity;
            this.note = "";
        }
    }

    public static List<LiveTableItem> getLiveTables() {
        List<LiveTableItem> list = new ArrayList<>();
        list.add(new LiveTableItem("Table 1", "Active", "#166534", "#dcfce7", "4 Items • Dine-In", "₹ 680.00"));
        list.add(new LiveTableItem("Table 3", "Billing", "#854d0e", "#fef9c3", "2 Items • Dine-In", "₹ 340.00"));
        list.add(new LiveTableItem("Table 6", "Cooking", "#991b1b", "#fee2e2", "5 Items • Dine-In", "₹ 1,120.00"));
        list.add(new LiveTableItem("Parcel #104", "Ready", "#1e40af", "#dbeafe", "3 Items • TakeAway", "₹ 450.00"));
        return list;
    }

    public static List<BestsellerItem> getBestsellers() {
        List<BestsellerItem> list = new ArrayList<>();
        list.add(new BestsellerItem("1. Paneer Butter Masala", "28 sold today", "₹ 7,840"));
        list.add(new BestsellerItem("2. Butter Naan", "54 sold today", "₹ 2,160"));
        list.add(new BestsellerItem("3. Chicken Dum Biryani", "22 sold today", "₹ 6,160"));
        list.add(new BestsellerItem("4. Cold Coffee with Ice Cream", "16 sold today", "₹ 1,920"));
        list.add(new BestsellerItem("5. Veg Crispy Roll", "14 sold today", "₹ 1,680"));
        return list;
    }

    public static List<RestoCategory> getRestoCategories() {
        List<RestoCategory> list = new ArrayList<>();
        list.add(new RestoCategory("cat_all", "ALL"));
        list.add(new RestoCategory("cat_starters", "Starters"));
        list.add(new RestoCategory("cat_main", "Main Course"));
        list.add(new RestoCategory("cat_breads", "Breads"));
        list.add(new RestoCategory("cat_beverages", "Beverages"));
        list.add(new RestoCategory("cat_south", "South Indian"));
        list.add(new RestoCategory("cat_chinese", "Chinese & Fast Food"));
        list.add(new RestoCategory("cat_desserts", "Desserts"));
        return list;
    }

    public static List<RestoItem> getRestoItems() {
        List<RestoItem> list = new ArrayList<>();
        list.add(new RestoItem("item_1", "Paneer Butter Masala", "Main Course", 280.0, null));
        list.add(new RestoItem("item_2", "Dal Makhani", "Main Course", 220.0, null));
        list.add(new RestoItem("item_3", "Kadhai Paneer", "Main Course", 270.0, null));
        list.add(new RestoItem("item_4", "Chicken Dum Biryani", "Main Course", 320.0, null));
        list.add(new RestoItem("item_5", "Mutton Rogan Josh", "Main Course", 420.0, null));
        list.add(new RestoItem("item_6", "Veg Spring Roll", "Starters", 180.0, null));
        list.add(new RestoItem("item_7", "Paneer Tikka", "Starters", 240.0, null));
        list.add(new RestoItem("item_8", "Chicken 65", "Starters", 260.0, null));
        list.add(new RestoItem("item_9", "Crispy Corn", "Starters", 160.0, null));
        list.add(new RestoItem("item_10", "Butter Naan", "Breads", 40.0, null));
        list.add(new RestoItem("item_11", "Garlic Naan", "Breads", 60.0, null));
        list.add(new RestoItem("item_12", "Tandoori Roti", "Breads", 25.0, null));
        list.add(new RestoItem("item_13", "Lassi", "Beverages", 80.0, null));
        list.add(new RestoItem("item_14", "Cold Coffee", "Beverages", 120.0, null));
        list.add(new RestoItem("item_15", "Fresh Lime Soda", "Beverages", 70.0, null));
        list.add(new RestoItem("item_16", "Masala Dosa", "South Indian", 110.0, null));
        list.add(new RestoItem("item_17", "Idli Sambar", "South Indian", 70.0, null));
        list.add(new RestoItem("item_18", "Veg Cheese Pizza", "Chinese & Fast Food", 250.0, null));
        list.add(new RestoItem("item_19", "Hakka Noodles", "Chinese & Fast Food", 190.0, null));
        list.add(new RestoItem("item_20", "Gulab Jamun", "Desserts", 90.0, null));
        list.add(new RestoItem("item_21", "Rasmalai", "Desserts", 110.0, null));
        return list;
    }
}
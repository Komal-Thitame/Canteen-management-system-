package com.restaurant.model;

public class FoodItem {
    private int fId;
    private String fName;
    private String fCategory; // "Breakfast", "Lunch", "Snacks", "Beverages"
    private double fPrize;
    private int fQuantity; // Inventory Stock
    private boolean fAvailability;

    public FoodItem() {}

    public FoodItem(int fId, String fName, String fCategory, double fPrize, int fQuantity, boolean fAvailability) {
        this.fId = fId;
        this.fName = fName;
        this.fCategory = fCategory;
        this.fPrize = fPrize;
        this.fQuantity = fQuantity;
        this.fAvailability = fAvailability;
    }

    public int getfId() { return fId; }
    public void setfId(int fId) { this.fId = fId; }

    public String getfName() { return fName; }
    public void setfName(String fName) { this.fName = fName; }

    public String getfCategory() { return fCategory; }
    public void setfCategory(String fCategory) { this.fCategory = fCategory; }

    public double getfPrize() { return fPrize; }
    public void setfPrize(double fPrize) { this.fPrize = fPrize; }

    public int getfQuantity() { return fQuantity; }
    public void setfQuantity(int fQuantity) { this.fQuantity = fQuantity; }

    public boolean isfAvailability() { return fAvailability; }
    public void setfAvailability(boolean fAvailability) { this.fAvailability = fAvailability; }

    @Override
    public String toString() {
        return fName;
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

/** Abstract item of a course. Each subclass works out its own cost (polymorphism). */
public abstract class TreatmentItem {
    private final String itemId;
    private final String description;
    private final double baseCost;

    protected TreatmentItem(String itemId, String description, double baseCost) {
        Contract.require(itemId != null && !itemId.isBlank(), "itemId must not be blank");
        Contract.require(description != null && !description.isBlank(), "item description must not be blank");
        Contract.require(baseCost >= 0, "item baseCost must be >= 0");
        this.itemId = itemId;
        this.description = description;
        this.baseCost = baseCost;
    }

    public String getItemId() { return itemId; }
    public String getDescription() { return description; }
    public double getBaseCost() { return baseCost; }

    /** The price of this item, worked out by the subclass. */
    public abstract double calculateCost();
}

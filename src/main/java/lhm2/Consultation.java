/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

public class Consultation extends TreatmentItem {
    private final String notes;

    public Consultation(String itemId, String description, double baseCost, String notes) {
        super(itemId, description, baseCost);
        this.notes = notes;
    }

    public String getNotes() { return notes; }

    /** A consultation is charged at its base cost. */
    @Override public double calculateCost() { return getBaseCost(); }
}

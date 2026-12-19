/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

public class Medicine extends TreatmentItem {
    private final String dosage;
    private final String tabletType; // GENERIC or BRANDED

    public Medicine(String itemId, String description, double baseCost, String dosage, String tabletType) {
        super(itemId, description, baseCost);
        Contract.require("GENERIC".equals(tabletType) || "BRANDED".equals(tabletType),
                "tabletType must be GENERIC or BRANDED");
        this.dosage = dosage;
        this.tabletType = tabletType;
    }

    public String getDosage() { return dosage; }
    public String getTabletType() { return tabletType; }

    /** Assumption: branded medicine costs 20% more than generic medicine. */
    @Override public double calculateCost() { return "BRANDED".equals(tabletType) ? getBaseCost() * 1.20 : getBaseCost(); }
}

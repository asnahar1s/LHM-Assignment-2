/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

public class Operation extends TreatmentItem {
    private final String theatre;
    private final String riskLevel; // LOW, MEDIUM or HIGH

    public Operation(String itemId, String description, double baseCost, String theatre, String riskLevel) {
        super(itemId, description, baseCost);
        Contract.require("LOW".equals(riskLevel) || "MEDIUM".equals(riskLevel) || "HIGH".equals(riskLevel),
                "riskLevel must be LOW, MEDIUM or HIGH");
        this.theatre = theatre;
        this.riskLevel = riskLevel;
    }

    public String getTheatre() { return theatre; }
    public String getRiskLevel() { return riskLevel; }

    /** Assumption: MEDIUM risk costs 15% more and HIGH risk 30% more than the base cost. */
    @Override public double calculateCost() {
        double factor = "HIGH".equals(riskLevel) ? 1.30 : ("MEDIUM".equals(riskLevel) ? 1.15 : 1.0);
        return getBaseCost() * factor;
    }
}

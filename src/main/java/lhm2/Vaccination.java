/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

public class Vaccination extends TreatmentItem {
    private final String vaccineName;
    private final int doseNumber;

    public Vaccination(String itemId, String description, double baseCost, String vaccineName, int doseNumber) {
        super(itemId, description, baseCost);
        Contract.require(doseNumber >= 1, "doseNumber must be >= 1");
        this.vaccineName = vaccineName;
        this.doseNumber = doseNumber;
    }

    public String getVaccineName() { return vaccineName; }
    public int getDoseNumber() { return doseNumber; }

    /** Assumption: the first dose is full price, follow-up doses are 10% cheaper. */
    @Override public double calculateCost() { return doseNumber == 1 ? getBaseCost() : getBaseCost() * 0.90; }
}

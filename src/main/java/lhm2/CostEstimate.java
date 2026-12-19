/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

/** One cost estimate of a course. A course may be re-estimated, so it owns 1..* of these. */
public class CostEstimate {
    private final String estimateId;
    private final double baseAmount;
    private final double surcharge;
    private boolean agreed = false;

    public CostEstimate(String estimateId, double baseAmount, double surcharge) {
        Contract.require(estimateId != null && !estimateId.isBlank(), "estimateId must not be blank");
        Contract.require(baseAmount >= 0, "baseAmount must be >= 0");
        Contract.require(surcharge >= 0, "surcharge must be >= 0");
        this.estimateId = estimateId;
        this.baseAmount = baseAmount;
        this.surcharge = surcharge;
    }

    public String getEstimateId() { return estimateId; }
    public double getBaseAmount() { return baseAmount; }
    public double getSurcharge() { return surcharge; }
    public boolean isAgreed() { return agreed; }

    public double getTotal() { return baseAmount + surcharge; }

    /** Records that the patient agreed to this estimate. */
    public void agree() { agreed = true; }
}

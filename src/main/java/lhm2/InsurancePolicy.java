/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

/** A policy issued by one Insurer. The surcharge rate is data held by the policy (risk R4 mitigation). */
public class InsurancePolicy {
    private final String policyNumber;
    private final double coverageLimit;
    private final double surchargeRate;   // 0.0 to 1.0
    private final Insurer insurer;        // issuedBy (exactly 1)

    public InsurancePolicy(String policyNumber, double coverageLimit, double surchargeRate, Insurer insurer) {
        Contract.require(policyNumber != null && !policyNumber.isBlank(), "policyNumber must not be blank");
        Contract.require(coverageLimit >= 0, "coverageLimit must be >= 0");
        Contract.require(surchargeRate >= 0 && surchargeRate <= 1, "surchargeRate must be between 0 and 1");
        Contract.require(insurer != null, "a policy needs an insurer");
        this.policyNumber = policyNumber;
        this.coverageLimit = coverageLimit;
        this.surchargeRate = surchargeRate;
        this.insurer = insurer;
    }

    public String getPolicyNumber() { return policyNumber; }
    public double getCoverageLimit() { return coverageLimit; }
    public double getSurchargeRate() { return surchargeRate; }
    public Insurer getInsurer() { return insurer; }

    /** The policy is treated as valid while it still has cover (assumption: the insurer confirms it). */
    public boolean verify() { return insurer != null && coverageLimit > 0; }

    public double calculateSurcharge(double baseCost) {
        Contract.require(baseCost >= 0, "baseCost must be >= 0");
        return baseCost * surchargeRate;
    }
}

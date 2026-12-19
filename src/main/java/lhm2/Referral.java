/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

public class Referral {
    private final String referralId;
    private final TreatmentCourse course;
    private final OtherHospital hospital;
    private final String reason;
    private final String direction;   // OUTGOING (analysis model used a String)
    private boolean submitted = false;

    public Referral(String referralId, TreatmentCourse course, OtherHospital hospital, String reason) {
        Contract.require(referralId != null && !referralId.isBlank(), "referralId must not be blank");
        Contract.require(course != null, "a referral needs a course");
        Contract.require(hospital != null, "a referral needs a hospital");
        Contract.require(reason != null && !reason.isBlank(), "reason must not be blank");
        this.referralId = referralId;
        this.course = course;
        this.hospital = hospital;
        this.reason = reason;
        this.direction = "OUTGOING";
    }

    public String getReferralId() { return referralId; }
    public TreatmentCourse getCourse() { return course; }
    public OtherHospital getHospital() { return hospital; }
    public String getReason() { return reason; }
    public String getDirection() { return direction; }
    public boolean isSubmitted() { return submitted; }

    public void submit() {
        Contract.require(!submitted, "referral was already submitted");
        Contract.require(hospital.acceptReferral(), "the hospital must accept referrals");
        submitted = true;
    }
}

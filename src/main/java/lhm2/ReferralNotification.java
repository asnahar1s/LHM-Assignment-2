/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

public class ReferralNotification extends Notification {
    private final String referredHospital;

    public ReferralNotification(NotificationGateway gateway, String referredHospital) {
        super(gateway);
        Contract.require(referredHospital != null && !referredHospital.isBlank(), "referredHospital must not be blank");
        this.referredHospital = referredHospital;
    }

    public String getReferredHospital() { return referredHospital; }

    @Override
    protected String buildMessage(TreatmentCourse c) {
        return String.format("Your treatment course %s has been referred to %s.", c.getCourseId(), referredHospital);
    }
}

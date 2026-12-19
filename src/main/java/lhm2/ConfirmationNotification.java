/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

public class ConfirmationNotification extends Notification {
    private final double agreedCost;

    public ConfirmationNotification(NotificationGateway gateway, double agreedCost) {
        super(gateway);
        Contract.require(agreedCost >= 0, "agreedCost must be >= 0");
        this.agreedCost = agreedCost;
    }

    public double getAgreedCost() { return agreedCost; }

    @Override
    protected String buildMessage(TreatmentCourse c) {
        return String.format("Your treatment course %s is confirmed (%d days). Agreed cost: %.2f",
                c.getCourseId(), c.getExpectedDuration(), agreedCost);
    }
}

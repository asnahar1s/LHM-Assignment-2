/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDateTime;

/** Abstraction side of the Bridge pattern: what is being sent. The gateway decides how. */
public abstract class Notification {
    private String message = "";
    private LocalDateTime sentAt;
    private NotificationGateway gateway;   // the bridge
    private Patient recipient;
    private boolean delivered = false;

    protected Notification(NotificationGateway gateway) {
        Contract.require(gateway != null, "a notification needs a gateway");
        this.gateway = gateway;
    }

    public String getMessage() { return message; }
    public LocalDateTime getSentAt() { return sentAt; }
    public NotificationGateway getGateway() { return gateway; }
    public Patient getRecipient() { return recipient; }
    public boolean isDelivered() { return delivered; }

    /** The gateway can be changed at run time (for example to fall back to another channel). */
    public void setGateway(NotificationGateway gateway) {
        Contract.require(gateway != null, "a notification needs a gateway");
        this.gateway = gateway;
    }

    /** Each kind of notification builds its own text. */
    protected abstract String buildMessage(TreatmentCourse c);

    /** Builds the message, then hands it to the gateway. Returns true if delivery succeeded. */
    public boolean send(TreatmentCourse c) {
        Contract.require(c != null, "course must not be null");
        recipient = c.getPatient();
        message = buildMessage(c);
        sentAt = LocalDateTime.now();
        delivered = gateway.deliver(this);
        return delivered;
    }
}

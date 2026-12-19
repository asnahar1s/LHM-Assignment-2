/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Concrete implementor: delivers by email (simulated: the message is stored in a log). */
public class EmailGateway implements NotificationGateway {
    private final String smtpHost;
    private final List<String> log = new ArrayList<>();

    public EmailGateway(String smtpHost) {
        Contract.require(smtpHost != null && !smtpHost.isBlank(), "smtpHost must not be blank");
        this.smtpHost = smtpHost;
    }

    public String getSmtpHost() { return smtpHost; }
    public List<String> getLog() { return Collections.unmodifiableList(log); }

    @Override
    public boolean deliver(Notification n) {
        String address = n.getRecipient() == null ? null : n.getRecipient().getEmail();
        if (address == null) return false;                 // no email address: delivery fails
        log.add("EMAIL via " + smtpHost + " to " + address + ": " + n.getMessage());
        return true;
    }
}

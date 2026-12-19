/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Concrete implementor: delivers by SMS (simulated: the message is stored in a log). */
public class SmsGateway implements NotificationGateway {
    private final String smsProvider;
    private final List<String> log = new ArrayList<>();

    public SmsGateway(String smsProvider) {
        Contract.require(smsProvider != null && !smsProvider.isBlank(), "smsProvider must not be blank");
        this.smsProvider = smsProvider;
    }

    public String getSmsProvider() { return smsProvider; }
    public List<String> getLog() { return Collections.unmodifiableList(log); }

    @Override
    public boolean deliver(Notification n) {
        String number = n.getRecipient() == null ? null : n.getRecipient().getPhone();
        if (number == null) return false;                  // no phone number: delivery fails
        log.add("SMS via " + smsProvider + " to " + number + ": " + n.getMessage());
        return true;
    }
}

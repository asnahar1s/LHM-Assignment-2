/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDateTime;

public class OnlineAppointment extends Appointment {
    private final String bookingReference;

    public OnlineAppointment(String appointmentId, Patient patient, LocalDateTime dateTime, String bookingReference) {
        super(appointmentId, patient, dateTime);
        Contract.require(bookingReference != null && !bookingReference.isBlank(), "bookingReference must not be blank");
        this.bookingReference = bookingReference;
    }

    public String getBookingReference() { return bookingReference; }

    /** Sends (simulated) the confirmation link; the booking is then confirmed. */
    public String sendConfirmationLink() {
        confirm();
        return "https://lhm.example/confirm/" + bookingReference;
    }

    @Override public AppointmentType getType() { return AppointmentType.ONLINE; }
    @Override public String describe() {
        return "Online appointment for " + getPatient().getName() + " (booking " + bookingReference + ")";
    }
}

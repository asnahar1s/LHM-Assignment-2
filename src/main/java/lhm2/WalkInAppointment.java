/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDateTime;

public class WalkInAppointment extends Appointment {
    private final LocalDateTime arrivalTime;

    public WalkInAppointment(String appointmentId, Patient patient, LocalDateTime arrivalTime) {
        super(appointmentId, patient, arrivalTime);
        this.arrivalTime = arrivalTime;
    }

    public LocalDateTime getArrivalTime() { return arrivalTime; }

    /** The patient has arrived at reception, so the appointment is confirmed. */
    public void checkIn() { confirm(); }

    @Override public AppointmentType getType() { return AppointmentType.WALK_IN; }
    @Override public String describe() { return "Walk-in at reception for " + getPatient().getName(); }
}

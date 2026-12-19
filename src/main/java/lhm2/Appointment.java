/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDateTime;

/** Parent of WalkInAppointment and OnlineAppointment (the Request Appointment generalisation). */
public abstract class Appointment {
    private final String appointmentId;
    private final Patient patient;
    private final LocalDateTime dateTime;
    private AppointmentStatus status = AppointmentStatus.REQUESTED;
    private Practitioner practitioner; // 0..1 until allocated
    private TreatmentCourse course;    // 0..1 : the course this appointment "starts" (Assignment 1 association)

    protected Appointment(String appointmentId, Patient patient, LocalDateTime dateTime) {
        Contract.require(appointmentId != null && !appointmentId.isBlank(), "appointmentId must not be blank");
        Contract.require(patient != null, "an appointment needs a patient");
        Contract.require(dateTime != null, "an appointment needs a date and time");
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.dateTime = dateTime;
    }

    public String getAppointmentId() { return appointmentId; }
    public Patient getPatient() { return patient; }
    public LocalDateTime getDateTime() { return dateTime; }
    public AppointmentStatus getStatus() { return status; }
    public Practitioner getPractitioner() { return practitioner; }
    public TreatmentCourse getCourse() { return course; }

    /** Called only by TreatmentCourse.linkAppointment so both ends of the association stay in step. */
    void setCourse(TreatmentCourse c) { this.course = c; }

    public void confirm() {
        Contract.require(status == AppointmentStatus.REQUESTED, "only a REQUESTED appointment can be confirmed");
        status = AppointmentStatus.CONFIRMED;
    }

    public void cancel() {
        Contract.require(status != AppointmentStatus.CANCELLED, "appointment is already cancelled");
        status = AppointmentStatus.CANCELLED;
    }

    public void allocate(Practitioner p) {
        Contract.require(p != null, "practitioner must not be null");
        Contract.require(status != AppointmentStatus.CANCELLED, "cannot allocate a cancelled appointment");
        this.practitioner = p;
    }

    public abstract AppointmentType getType();
    public abstract String describe();
}

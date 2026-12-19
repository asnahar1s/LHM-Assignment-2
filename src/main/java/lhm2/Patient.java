/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Patient extends Person {
    public static final String CHANNEL_EMAIL = "EMAIL";
    public static final String CHANNEL_SMS = "SMS";

    private String address = "";
    private String preferredChannel;
    private final MedicalRecord medicalRecord;                          // exactly 1 (composition)
    private InsurancePolicy insurancePolicy;                            // 0..1
    private Practitioner contactPractitioner;                           // 0..1
    private final List<Appointment> appointments = new ArrayList<>();   // 0..*
    private final List<TreatmentCourse> courses = new ArrayList<>();    // 0..*

    public Patient(String personId, String name, LocalDate dob, String phone, String email) {
        super(personId, name, dob, phone, email);
        Contract.require(hasContact(), "a patient needs a phone number or an email");
        this.medicalRecord = new MedicalRecord("MR-" + personId);
        this.preferredChannel = getEmail() != null ? CHANNEL_EMAIL : CHANNEL_SMS;
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address == null ? "" : address; }

    public String getPreferredChannel() { return preferredChannel; }
    public void setPreferredChannel(String channel) {
        Contract.require(CHANNEL_EMAIL.equals(channel) || CHANNEL_SMS.equals(channel),
                "channel must be EMAIL or SMS");
        this.preferredChannel = channel;
    }

    public MedicalRecord getMedicalRecord() { return medicalRecord; }

    public InsurancePolicy getInsurancePolicy() { return insurancePolicy; }
    public void setInsurancePolicy(InsurancePolicy policy) { this.insurancePolicy = policy; }
    public boolean isInsured() { return insurancePolicy != null; }

    public Practitioner getContactPractitioner() { return contactPractitioner; }
    public void setContactPractitioner(Practitioner p) { this.contactPractitioner = p; }

    public void addAppointment(Appointment a) { appointments.add(a); }
    public List<Appointment> getAppointments() { return Collections.unmodifiableList(appointments); }

    public void addCourse(TreatmentCourse c) { courses.add(c); }
    public List<TreatmentCourse> getCourses() { return Collections.unmodifiableList(courses); }

    /**
     * OCL navigation:
     * def: activeItems : Collection(TreatmentItem) =
     *      self.courses->select(c | c.status = CourseStatus::ACTIVE)->collect(c | c.items)->flatten()
     */
    public List<TreatmentItem> getActiveItems() {
        return courses.stream()
                .filter(c -> c.getStatus() == CourseStatus.ACTIVE)
                .flatMap(c -> c.getItems().stream())
                .collect(Collectors.toList());
    }

    @Override
    public String getRole() { return "Patient"; }
}

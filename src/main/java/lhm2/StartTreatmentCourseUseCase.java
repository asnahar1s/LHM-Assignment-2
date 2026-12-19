/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Plays the Receptionist's part: follows the "Start Treatment Course" use case step by step. */
public class StartTreatmentCourseUseCase {
    private final LHMSystem sys;
    private final Receptionist receptionist;

    public StartTreatmentCourseUseCase(LHMSystem sys, Receptionist receptionist) {
        Contract.require(sys != null && receptionist != null, "system and receptionist are needed");
        this.sys = sys;
        this.receptionist = receptionist;
    }

    /**
     * @param referralHospital name of another hospital if the treatment is not available here (flow 5.1), else null
     * @param patientAgrees    whether the patient agrees to the estimate (flow 8.1 when false)
     */
    public TreatmentCourse execute(String patientId, String newName, LocalDate newDob, String newContact,
                                   AppointmentType type, int durationDays, List<TreatmentItem> items,
                                   String referralHospital, boolean patientAgrees) {
        // Pre-condition of the use case
        Contract.require(receptionist.isLoggedIn(), "the receptionist must be logged in");

        // Step 1 (+ extend: Register Patient)
        Patient patient = (patientId == null) ? null : sys.searchPatient(patientId);
        if (patient == null) patient = sys.registerPatient(newName, newDob, newContact);

        // Step 2 (include: Request Appointment)
        Appointment appointment = sys.requestAppointment(patient.getPersonId(), type);

        // Step 3: show history and allergies
        List<Allergy> allergies = sys.reviewHistoryAndAllergies(patient.getPersonId());
        System.out.println("  " + (allergies.isEmpty() ? "No allergies recorded" : "ALLERGY WARNING: " + allergies)
                + " | History: " + patient.getMedicalRecord().getHistory());

        // Step 4 (include: Allocate Practitioner)
        Optional<Practitioner> practitioner = sys.allocatePractitioner(appointment.getAppointmentId());
        if (practitioner.isEmpty()) throw new NoPractitionerAvailableException(sys.nextAvailableSlot());

        // Step 5: create the course (started by the appointment) and enter the items
        TreatmentCourse course = sys.startTreatmentCourse(patient.getPersonId(), practitioner.get().getStaffId(), durationDays,
                appointment.getAppointmentId());
        for (TreatmentItem item : items) sys.addItem(course.getCourseId(), item);

        // Alternative 5.1 (extend: Refer to Other Hospital, then Send Notification "referral")
        if (referralHospital != null) {
            sys.referToOtherHospital(course.getCourseId(), referralHospital);
            sys.sendNotification(course.getCourseId(), LHMSystem.KIND_REFERRAL);
            return course;
        }

        // Step 6 and 7 (include: Estimate Treatment Cost; insurance is handled inside, flows 6.1 / 6.2)
        sys.estimateCost(course.getCourseId());

        // Step 8 / alternative 8.1
        if (!patientAgrees) {
            sys.cancelCourse(course.getCourseId());
            return course;
        }

        // Steps 8 and 9, then alternative 9.1 (extend: Send Notification "confirmation")
        sys.confirmEstimate(course.getCourseId());
        sys.sendNotification(course.getCourseId(), LHMSystem.KIND_CONFIRMATION);
        return course;
    }
}

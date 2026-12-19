/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LHMSystemTest {
    private LHMSystem sys;
    private Receptionist rita;

    @BeforeEach
    void setUp() {
        sys = SeedData.load();
        rita = SeedData.newReceptionist();
        rita.login();
    }

    /** A PENDING course for the patient, with the three standard items (base cost 200.00). */
    private TreatmentCourse pendingCourse(String patientId) {
        TreatmentCourse c = sys.startTreatmentCourse(patientId, "DOC1", 5);
        for (TreatmentItem item : SeedData.standardItems()) sys.addItem(c.getCourseId(), item);
        return c;
    }

    /** An ACTIVE course for the patient with the chosen practitioner. */
    private TreatmentCourse activeCourse(String patientId, String staffId) {
        TreatmentCourse c = sys.startTreatmentCourse(patientId, staffId, 3);
        for (TreatmentItem item : SeedData.standardItems()) sys.addItem(c.getCourseId(), item);
        sys.estimateCost(c.getCourseId());
        sys.confirmEstimate(c.getCourseId());
        return c;
    }

    private TreatmentCourse runUseCase(String patientId, String referral, boolean agrees) {
        return new StartTreatmentCourseUseCase(sys, rita)
                .execute(patientId, null, null, null, AppointmentType.WALK_IN, 5, SeedData.standardItems(), referral, agrees);
    }

    // ---------- Step 1: search and register (OCL registerPatient) ----------
    @Test @DisplayName("registerPatient adds exactly one patient (post-condition)")
    void registerPatientAddsOne() {
        int before = sys.getPatients().size();
        Patient p = sys.registerPatient("Nina", LocalDate.of(2000, 1, 1), "nina@x.com");
        assertEquals(before + 1, sys.getPatients().size());
        assertSame(p, sys.searchPatient(p.getPersonId()));
    }

    @Test @DisplayName("registerPatient rejects a blank name (pre-condition)")
    void registerPatientBlankName() {
        assertThrows(Contract.PreconditionViolation.class,
                () -> sys.registerPatient(" ", LocalDate.of(2000, 1, 1), "nina@x.com"));
    }

    @Test @DisplayName("registerPatient rejects a future date of birth")
    void registerPatientFutureDob() {
        assertThrows(Contract.PreconditionViolation.class,
                () -> sys.registerPatient("Baby", LocalDate.now().plusDays(1), "baby@x.com"));
    }

    @Test @DisplayName("registerPatient rejects a missing contact")
    void registerPatientNoContact() {
        assertThrows(Contract.PreconditionViolation.class,
                () -> sys.registerPatient("Nina", LocalDate.of(2000, 1, 1), ""));
    }

    @Test
    void searchUnknownPatientReturnsNull() { assertNull(sys.searchPatient("NOPE")); }

    @Test @DisplayName("Every patient owns exactly one MedicalRecord (composition 1 to 1)")
    void patientOwnsMedicalRecord() {
        Patient p = sys.registerPatient("Nina", LocalDate.of(2000, 1, 1), "0207123456");
        assertNotNull(p.getMedicalRecord());
        assertTrue(p.getMedicalRecord().getAllergies().isEmpty());
    }

    // ---------- Step 2: appointments (generalisation + polymorphism) ----------
    @Test @DisplayName("Online and walk-in appointments behave differently (polymorphism)")
    void appointmentPolymorphism() {
        Appointment a = sys.requestAppointment("PAT901", AppointmentType.ONLINE);
        Appointment b = sys.requestAppointment("PAT901", AppointmentType.WALK_IN);
        assertTrue(a instanceof OnlineAppointment);
        assertTrue(b instanceof WalkInAppointment);
        assertTrue(a.describe().contains("Online"));
        assertTrue(b.describe().contains("Walk-in"));
        assertEquals(AppointmentStatus.CONFIRMED, a.getStatus());
        assertEquals(AppointmentStatus.CONFIRMED, b.getStatus());
        assertEquals(2, sys.searchPatient("PAT901").getAppointments().size());
    }

    @Test
    void appointmentForUnknownPatientFails() {
        assertThrows(Contract.PreconditionViolation.class,
                () -> sys.requestAppointment("NOPE", AppointmentType.WALK_IN));
    }

    @Test
    void cancelledAppointmentCannotBeCancelledAgain() {
        Appointment a = sys.requestAppointment("PAT901", AppointmentType.WALK_IN);
        a.cancel();
        assertThrows(Contract.PreconditionViolation.class, a::cancel);
    }

    // ---------- Step 3: history and allergies ----------
    @Test
    void reviewShowsAllergies() {
        List<Allergy> allergies = sys.reviewHistoryAndAllergies("PAT900");
        assertEquals(1, allergies.size());
        assertEquals("SEVERE", allergies.get(0).getSeverity());
        assertTrue(sys.searchPatient("PAT900").getMedicalRecord().getHistory().contains("Filling 2022"));
    }

    @Test
    void reviewWithoutAllergiesIsEmpty() { assertTrue(sys.reviewHistoryAndAllergies("PAT901").isEmpty()); }

    // ---------- Step 4: allocate practitioner ----------
    @Test
    void allocatePractitionerFindsAvailableDoctor() {
        Appointment a = sys.requestAppointment("PAT901", AppointmentType.WALK_IN);
        Optional<Practitioner> p = sys.allocatePractitioner(a.getAppointmentId());
        assertTrue(p.isPresent());
        assertSame(p.get(), a.getPractitioner());
        assertSame(p.get(), sys.searchPatient("PAT901").getContactPractitioner());
    }

    @Test
    void allocateSkipsBusyPractitioner() {
        activeCourse("PAT901", "DOC1");
        activeCourse("PAT901", "DOC1");                     // DOC1 can only handle 2 active courses
        Appointment a = sys.requestAppointment("PAT900", AppointmentType.WALK_IN);
        assertEquals("DOC2", sys.allocatePractitioner(a.getAppointmentId()).get().getStaffId());
    }

    @Test
    void allocateReturnsEmptyWhenEveryoneIsBusy() {
        activeCourse("PAT901", "DOC1");
        activeCourse("PAT901", "DOC1");
        activeCourse("PAT900", "DOC2");
        Appointment a = sys.requestAppointment("PAT902", AppointmentType.WALK_IN);
        assertTrue(sys.allocatePractitioner(a.getAppointmentId()).isEmpty());
        assertNotNull(sys.nextAvailableSlot());
    }

    // ---------- Step 5: create the course ----------
    @Test @DisplayName("New course is an empty PENDING course with one KEY assignment")
    void startCourseIsPending() {
        TreatmentCourse c = sys.startTreatmentCourse("PAT901", "DOC1", 5);
        assertEquals(CourseStatus.PENDING, c.getStatus());
        assertTrue(c.getItems().isEmpty());
        assertEquals(1, c.getAssignments().size());
        assertEquals("KEY", c.getAssignments().get(0).getRole());
        assertEquals("DOC1", c.getKeyPractitioner().getStaffId());
    }

    @Test
    void zeroDurationViolatesPrecondition() {
        assertThrows(Contract.PreconditionViolation.class, () -> sys.startTreatmentCourse("PAT901", "DOC1", 0));
    }

    @Test
    void unknownPractitionerRejected() {
        assertThrows(Contract.PreconditionViolation.class, () -> sys.startTreatmentCourse("PAT901", "NOPE", 3));
    }

    // ---------- Items (abstract class + polymorphism) ----------
    @Test @DisplayName("Each TreatmentItem subclass works out its own cost (polymorphism)")
    void itemCostsArePolymorphic() {
        TreatmentItem[] items = {
            new Consultation("C", "Consultation", 50, "-"),
            new Operation("O", "Operation", 100, "T1", "HIGH"),
            new Vaccination("V", "Vaccination", 40, "Flu", 2),
            new Medicine("M", "Medicine", 50, "1 x daily", "BRANDED")
        };
        assertEquals(50.0, items[0].calculateCost(), 0.001);
        assertEquals(130.0, items[1].calculateCost(), 0.001);
        assertEquals(36.0, items[2].calculateCost(), 0.001);
        assertEquals(60.0, items[3].calculateCost(), 0.001);
    }

    @Test
    void negativeBaseCostRejected() {
        assertThrows(Contract.PreconditionViolation.class, () -> new Consultation("C", "Bad", -1, "-"));
    }

    @Test
    void invalidRiskLevelRejected() {
        assertThrows(Contract.PreconditionViolation.class, () -> new Operation("O", "Bad", 10, "T1", "EXTREME"));
    }

    @Test @DisplayName("BR4: items cannot be added once the course is ACTIVE")
    void cannotAddItemAfterConfirmation() {
        TreatmentCourse c = activeCourse("PAT901", "DOC1");
        assertThrows(Contract.PreconditionViolation.class,
                () -> sys.addItem(c.getCourseId(), new Consultation("C2", "Late", 10, "-")));
    }

    // ---------- Steps 6 and 7: estimate (flows 6.1 and 6.2) ----------
    @Test @DisplayName("Uninsured patient: estimate equals the sum of item costs, no surcharge")
    void estimateUninsured() {
        TreatmentCourse c = pendingCourse("PAT901");
        CostEstimate e = sys.estimateCost(c.getCourseId());
        assertEquals(200.0, e.getBaseAmount(), 0.001);
        assertEquals(0.0, e.getSurcharge(), 0.001);
        assertEquals(200.0, e.getTotal(), 0.001);
        assertEquals(CourseStatus.PENDING, c.getStatus());
    }

    @Test @DisplayName("Insured patient with a valid policy: 10% surcharge")
    void estimateInsuredSurcharge() {
        TreatmentCourse c = pendingCourse("PAT900");
        CostEstimate e = sys.estimateCost(c.getCourseId());
        assertEquals(200.0, e.getBaseAmount(), 0.001);
        assertEquals(20.0, e.getSurcharge(), 0.001);
        assertEquals(220.0, e.getTotal(), 0.001);
    }

    @Test @DisplayName("Policy with no cover left is not verified: no surcharge")
    void estimateInvalidPolicy() {
        TreatmentCourse c = pendingCourse("PAT902");
        assertEquals(0.0, sys.estimateCost(c.getCourseId()).getSurcharge(), 0.001);
    }

    @Test
    void estimateWithNoItemsFails() {
        TreatmentCourse c = sys.startTreatmentCourse("PAT901", "DOC1", 3);
        assertThrows(Contract.PreconditionViolation.class, () -> sys.estimateCost(c.getCourseId()));
    }

    @Test @DisplayName("A course can be re-estimated: it keeps every estimate (composition 1 to 1..*)")
    void reEstimateKeepsHistory() {
        TreatmentCourse c = pendingCourse("PAT901");
        sys.estimateCost(c.getCourseId());
        sys.addItem(c.getCourseId(), new Consultation("C9", "Extra visit", 30, "-"));
        CostEstimate second = sys.estimateCost(c.getCourseId());
        assertEquals(2, c.getEstimates().size());
        assertEquals(230.0, second.getTotal(), 0.001);
        assertSame(second, c.getLatestEstimate());
    }

    @Test
    void verifyInsuranceReturnsSurchargeRate() {
        assertEquals(0.10, sys.verifyInsurance("POL-1001"), 0.0001);
        assertEquals(0.0, sys.verifyInsurance("POL-9999"), 0.0001);
        assertEquals(0.0, sys.verifyInsurance("UNKNOWN"), 0.0001);
    }

    @Test
    void verifyInsuranceBlankRejected() {
        assertThrows(Contract.PreconditionViolation.class, () -> sys.verifyInsurance(" "));
    }

    @Test
    void policyCalculatesSurchargeAndRejectsBadRate() {
        InsurancePolicy policy = new InsurancePolicy("P1", 1000, 0.25, new Insurer("Ins"));
        assertEquals(25.0, policy.calculateSurcharge(100), 0.001);
        assertThrows(Contract.PreconditionViolation.class, () -> new InsurancePolicy("P2", 1000, 1.5, new Insurer("Ins")));
    }

    // ---------- Step 8 and 9: confirm, cancel, complete ----------
    @Test
    void confirmActivatesCourse() {
        TreatmentCourse c = pendingCourse("PAT901");
        sys.estimateCost(c.getCourseId());
        sys.confirmEstimate(c.getCourseId());
        assertEquals(CourseStatus.ACTIVE, c.getStatus());
        assertTrue(c.getLatestEstimate().isAgreed());
    }

    @Test
    void confirmWithoutEstimateFails() {
        TreatmentCourse c = pendingCourse("PAT901");
        assertThrows(Contract.PreconditionViolation.class, () -> sys.confirmEstimate(c.getCourseId()));
    }

    @Test
    void cancelSetsCancelled() {
        TreatmentCourse c = pendingCourse("PAT901");
        sys.estimateCost(c.getCourseId());
        sys.cancelCourse(c.getCourseId());
        assertEquals(CourseStatus.CANCELLED, c.getStatus());
    }

    @Test @DisplayName("BR10: an ACTIVE course cannot be cancelled")
    void cannotCancelActiveCourse() {
        TreatmentCourse c = activeCourse("PAT901", "DOC1");
        assertThrows(Contract.PreconditionViolation.class, () -> sys.cancelCourse(c.getCourseId()));
    }

    @Test
    void durationCanChangeOnlyWhilePending() {
        TreatmentCourse c = pendingCourse("PAT901");
        c.changeDuration(9);
        assertEquals(9, c.getExpectedDuration());
        sys.estimateCost(c.getCourseId());
        sys.confirmEstimate(c.getCourseId());
        assertThrows(Contract.PreconditionViolation.class, () -> c.changeDuration(4));
    }

    @Test
    void completeActiveCourse() {
        TreatmentCourse c = activeCourse("PAT901", "DOC1");
        c.complete();
        assertEquals(CourseStatus.COMPLETED, c.getStatus());
        assertNotNull(c.getCompletionDate());
    }

    @Test
    void completePendingCourseRejected() {
        TreatmentCourse c = pendingCourse("PAT901");
        assertThrows(Contract.PreconditionViolation.class, c::complete);
    }

    // ---------- Flow 5.1: referral ----------
    @Test
    void referSubmitsAndMarksReferred() {
        TreatmentCourse c = pendingCourse("PAT901");
        Referral r = sys.referToOtherHospital(c.getCourseId(), "City General Hospital");
        assertTrue(r.isSubmitted());
        assertEquals("OUTGOING", r.getDirection());
        assertSame(r, c.getReferral());
        assertEquals(CourseStatus.REFERRED, c.getStatus());
    }

    @Test
    void referToUnknownHospitalFails() {
        TreatmentCourse c = pendingCourse("PAT901");
        assertThrows(Contract.PreconditionViolation.class, () -> sys.referToOtherHospital(c.getCourseId(), "Nowhere"));
    }

    @Test
    void referToHospitalThatRefusesFails() {
        TreatmentCourse c = pendingCourse("PAT901");
        assertThrows(Contract.PreconditionViolation.class, () -> sys.referToOtherHospital(c.getCourseId(), "North Clinic"));
    }

    @Test
    void activeCourseCannotBeReferred() {
        TreatmentCourse c = activeCourse("PAT901", "DOC1");
        assertThrows(Contract.PreconditionViolation.class, () -> sys.referToOtherHospital(c.getCourseId(), "City General Hospital"));
    }

    // ---------- Flow 9.1 and the Bridge pattern ----------
    @Test @DisplayName("Bridge: an SMS patient is notified through the SmsGateway")
    void notificationUsesPreferredChannelSms() {
        activeCourse("PAT901", "DOC1");
        sys.sendNotification("CRS001", LHMSystem.KIND_CONFIRMATION);
        Notification n = sys.getNotifications().get(0);
        assertTrue(n.getGateway() instanceof SmsGateway);
        assertTrue(n instanceof ConfirmationNotification);
        assertTrue(n.isDelivered());
        assertTrue(n.getMessage().contains("CRS001"));
    }

    @Test @DisplayName("Bridge: an email patient is notified through the EmailGateway")
    void notificationUsesPreferredChannelEmail() {
        activeCourse("PAT900", "DOC1");
        sys.sendNotification("CRS001", LHMSystem.KIND_CONFIRMATION);
        assertTrue(sys.getNotifications().get(0).getGateway() instanceof EmailGateway);
    }

    @Test @DisplayName("R5 mitigation: when SMS fails the other gateway is used")
    void notificationFallsBackToOtherChannel() {
        activeCourse("PAT903", "DOC1");               // Lina prefers SMS but has no phone number
        sys.sendNotification("CRS001", LHMSystem.KIND_CONFIRMATION);
        Notification n = sys.getNotifications().get(0);
        assertTrue(n.getGateway() instanceof EmailGateway);
        assertTrue(n.isDelivered());
    }

    @Test
    void confirmationNeedsActiveCourse() {
        TreatmentCourse c = pendingCourse("PAT901");
        assertThrows(Contract.PreconditionViolation.class,
                () -> sys.sendNotification(c.getCourseId(), LHMSystem.KIND_CONFIRMATION));
    }

    @Test
    void referralNoticeNeedsReferredCourse() {
        TreatmentCourse c = pendingCourse("PAT901");
        assertThrows(Contract.PreconditionViolation.class,
                () -> sys.sendNotification(c.getCourseId(), LHMSystem.KIND_REFERRAL));
    }

    @Test
    void unknownNotificationKindRejected() {
        TreatmentCourse c = activeCourse("PAT901", "DOC1");
        assertThrows(Contract.PreconditionViolation.class, () -> sys.sendNotification(c.getCourseId(), "reminder"));
    }

    @Test @DisplayName("Bridge: the gateway of a notification can be switched at run time")
    void gatewayCanBeSwitchedAtRunTime() {
        TreatmentCourse c = activeCourse("PAT900", "DOC1");
        EmailGateway email = new EmailGateway("smtp.test");
        SmsGateway sms = new SmsGateway("sms.test");
        Notification n = new ConfirmationNotification(email, 220.0);
        assertTrue(n.send(c));
        assertEquals(1, email.getLog().size());
        n.setGateway(sms);
        assertTrue(n.send(c));
        assertEquals(1, sms.getLog().size());
    }

    // ---------- Whole use case: main scenario and every alternative flow ----------
    @Test @DisplayName("Main success scenario ends ACTIVE with total 200.00")
    void useCaseMainScenario() {
        TreatmentCourse c = runUseCase("PAT901", null, true);
        assertEquals(CourseStatus.ACTIVE, c.getStatus());
        assertEquals(200.0, c.getTotalCost(), 0.001);
        assertEquals(1, sys.getNotifications().size());
    }

    @Test @DisplayName("Alt 1: an unknown patient is registered first")
    void useCaseRegistersNewPatient() {
        int before = sys.getPatients().size();
        new StartTreatmentCourseUseCase(sys, rita).execute(null, "Nina", LocalDate.of(2000, 1, 1),
                "nina@x.com", AppointmentType.ONLINE, 3, SeedData.standardItems(), null, true);
        assertEquals(before + 1, sys.getPatients().size());
    }

    @Test @DisplayName("Alt 6.1: insured patient pays the surcharge")
    void useCaseInsured() {
        assertEquals(220.0, runUseCase("PAT900", null, true).getTotalCost(), 0.001);
    }

    @Test @DisplayName("Alt 6.1 (policy not verified): no surcharge")
    void useCaseInvalidPolicy() {
        assertEquals(200.0, runUseCase("PAT902", null, true).getTotalCost(), 0.001);
    }

    @Test @DisplayName("Alt 8.1: patient disagrees, course CANCELLED")
    void useCasePatientDisagrees() {
        TreatmentCourse c = runUseCase("PAT901", null, false);
        assertEquals(CourseStatus.CANCELLED, c.getStatus());
        assertTrue(sys.getNotifications().isEmpty());
    }

    @Test @DisplayName("Alt 5.1: treatment not available here, course REFERRED and patient notified")
    void useCaseReferral() {
        TreatmentCourse c = runUseCase("PAT901", "City General Hospital", true);
        assertEquals(CourseStatus.REFERRED, c.getStatus());
        assertEquals(1, sys.getNotifications().size());
        assertTrue(sys.getNotifications().get(0) instanceof ReferralNotification);
    }

    @Test @DisplayName("Sequence diagram [none available]: next slot is offered")
    void useCaseNoPractitionerAvailable() {
        activeCourse("PAT901", "DOC1");
        activeCourse("PAT901", "DOC1");
        activeCourse("PAT900", "DOC2");
        NoPractitionerAvailableException ex = assertThrows(NoPractitionerAvailableException.class,
                () -> runUseCase("PAT902", null, true));
        assertNotNull(ex.getNextSlot());
    }

    @Test @DisplayName("Pre-condition of the use case: the receptionist must be logged in")
    void useCaseNeedsLoggedInReceptionist() {
        rita.logout();
        assertThrows(Contract.PreconditionViolation.class, () -> runUseCase("PAT901", null, true));
    }

    // ---------- Invariants, navigation, multiplicities ----------
    @Test
    void totalAlwaysEqualsBasePlusSurcharge() {
        TreatmentCourse c = pendingCourse("PAT900");
        CostEstimate e = sys.estimateCost(c.getCourseId());
        assertEquals(e.getBaseAmount() + e.getSurcharge(), e.getTotal(), 0.0001);
    }

    @Test @DisplayName("OCL navigation: Patient.activeItems only uses ACTIVE courses")
    void navigationActiveItems() {
        activeCourse("PAT901", "DOC1");
        pendingCourse("PAT901");
        Patient p = sys.searchPatient("PAT901");
        assertEquals(3, p.getActiveItems().size());
        assertEquals(2, p.getCourses().size());
    }

    @Test
    void listTreatmentCoursesReturnsAllCourses() {
        pendingCourse("PAT901");
        activeCourse("PAT900", "DOC1");
        assertEquals(2, sys.listTreatmentCourses().size());
    }

    @Test
    void personRolesArePolymorphic() {
        assertEquals("Patient", sys.searchPatient("PAT901").getRole());
        assertEquals("Receptionist", rita.getRole());
        assertEquals("Practitioner", sys.getPractitioner("DOC1").getRole());
    }

    @Test
    void receptionistLoginLogout() {
        Receptionist r = SeedData.newReceptionist();
        assertFalse(r.isLoggedIn());
        assertTrue(r.login());
        assertTrue(r.isLoggedIn());
        r.logout();
        assertFalse(r.isLoggedIn());
    }

    // ---------- Assignment 1 associations: Appointment "starts" Course; Policy funds Course ----------
    @Test @DisplayName("Appointment starts a course: both ends of the association are linked")
    void appointmentStartsCourse() {
        Appointment a = sys.requestAppointment("PAT901", AppointmentType.WALK_IN);
        TreatmentCourse c = sys.startTreatmentCourse("PAT901", "DOC1", 3, a.getAppointmentId());
        assertSame(a, c.getAppointment());
        assertSame(c, a.getCourse());
    }

    @Test @DisplayName("An appointment of another patient cannot start the course")
    void appointmentOfOtherPatientRejected() {
        Appointment a = sys.requestAppointment("PAT900", AppointmentType.WALK_IN);
        assertThrows(Contract.PreconditionViolation.class,
                () -> sys.startTreatmentCourse("PAT901", "DOC1", 3, a.getAppointmentId()));
    }

    @Test @DisplayName("A verified policy funds the course; an uninsured patient's course has no policy")
    void policyFundsCourse() {
        TreatmentCourse insured = pendingCourse("PAT900");
        sys.estimateCost(insured.getCourseId());
        assertEquals("POL-1001", insured.getFundedBy().getPolicyNumber());
        TreatmentCourse uninsured = pendingCourse("PAT901");
        sys.estimateCost(uninsured.getCourseId());
        assertNull(uninsured.getFundedBy());
    }
    @Test @DisplayName("SysOps reject an unknown course id (pre-condition)")
    void unknownCourseIdIsRejected() {
        assertThrows(Contract.PreconditionViolation.class, () -> sys.estimateCost("NOPE"));
        assertThrows(Contract.PreconditionViolation.class, () -> sys.confirmEstimate("NOPE"));
        assertThrows(Contract.PreconditionViolation.class, () -> sys.cancelCourse("NOPE"));
        assertThrows(Contract.PreconditionViolation.class,
                () -> sys.addItem("NOPE", new Consultation("C9", "x", 10, "-")));
        assertThrows(Contract.PreconditionViolation.class,
                () -> sys.referToOtherHospital("NOPE", "City General Hospital"));
        assertThrows(Contract.PreconditionViolation.class,
                () -> sys.sendNotification("NOPE", LHMSystem.KIND_CONFIRMATION));
    }
}


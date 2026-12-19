/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Facade («system» class in Assignment 1). Each public method is a SysOp of the use case.
 * The OCL contract of each method is written above it and enforced with Contract.
 */
public class LHMSystem {
    public static final String KIND_CONFIRMATION = "confirmation";
    public static final String KIND_REFERRAL = "referral";

    private final Map<String, Patient> patients = new LinkedHashMap<>();
    private final Map<String, Practitioner> practitioners = new LinkedHashMap<>();   // key = staffId
    private final Map<String, Appointment> appointments = new LinkedHashMap<>();
    private final Map<String, TreatmentCourse> courses = new LinkedHashMap<>();
    private final Map<String, OtherHospital> hospitals = new LinkedHashMap<>();      // key = name
    private final List<Notification> notifications = new ArrayList<>();
    private final NotificationGateway emailGateway;
    private final NotificationGateway smsGateway;
    private int patientCounter = 0, appointmentCounter = 0, courseCounter = 0, estimateCounter = 0, referralCounter = 0;

    public LHMSystem() {
        this(new EmailGateway("smtp.lhm.example"), new SmsGateway("LHM-SMS-Provider"));
    }

    /** The two gateways are injected so tests can supply other implementations. */
    public LHMSystem(NotificationGateway emailGateway, NotificationGateway smsGateway) {
        Contract.require(emailGateway != null && smsGateway != null, "both gateways are needed");
        this.emailGateway = emailGateway;
        this.smsGateway = smsGateway;
    }

    // ---------- set-up helpers (not SysOps) ----------
    public void addPractitioner(Practitioner p) { practitioners.put(p.getStaffId(), p); }
    public void addPatient(Patient p) { patients.put(p.getPersonId(), p); }
    public void addHospital(OtherHospital h) { hospitals.put(h.getName(), h); }
    public TreatmentCourse getCourse(String courseId) { return courses.get(courseId); }
    public Practitioner getPractitioner(String staffId) { return practitioners.get(staffId); }
    public Collection<Patient> getPatients() { return Collections.unmodifiableCollection(patients.values()); }
    public List<Notification> getNotifications() { return Collections.unmodifiableList(notifications); }

    // ---------- SysOps ----------
    /*
     * context LHMSystem::searchPatient(patientId : String) : Patient
     * pre:  patientId <> null and patientId <> ''
     */
    public Patient searchPatient(String patientId) {
        Contract.require(patientId != null && !patientId.isBlank(), "patientId must not be blank");
        return patients.get(patientId);
    }

    /*
     * context LHMSystem::registerPatient(name : String, dob : Date, contact : String) : Patient
     * pre:  name <> '' and contact <> '' and dob <= Date::now()
     * post: self.patients->size() = self.patients@pre->size() + 1
     * post: self.patients->includes(result) and result.name = name
     */
    public Patient registerPatient(String name, LocalDate dob, String contact) {
        Contract.require(contact != null && !contact.isBlank(), "contact must not be blank");
        int before = patients.size();
        String id = String.format("PAT%03d", ++patientCounter);
        boolean isEmail = contact.contains("@");
        Patient p = new Patient(id, name, dob, isEmail ? null : contact, isEmail ? contact : null);
        patients.put(id, p);
        Contract.ensure(patients.size() == before + 1, "patients grew by one");
        Contract.ensure(patients.containsValue(p) && p.getName().equals(name), "patient stored");
        return p;
    }

    /*
     * context LHMSystem::requestAppointment(patientId : String, type : AppointmentType) : Appointment
     * pre:  self.patients->exists(p | p.personId = patientId)
     * post: result.patient.appointments->size() = result.patient.appointments@pre->size() + 1
     * post: result.type = type and result.status = AppointmentStatus::CONFIRMED
     */
    public Appointment requestAppointment(String patientId, AppointmentType type) {
        Patient patient = patients.get(patientId);
        Contract.require(patient != null, "patient must exist");
        Contract.require(type != null, "appointment type must be given");
        int before = patient.getAppointments().size();
        String id = String.format("APP%03d", ++appointmentCounter);
        LocalDateTime now = LocalDateTime.now();
        Appointment a;
        if (type == AppointmentType.ONLINE) {
            OnlineAppointment online = new OnlineAppointment(id, patient, now, "BK-" + id);
            online.sendConfirmationLink();
            a = online;
        } else {
            WalkInAppointment walkIn = new WalkInAppointment(id, patient, now);
            walkIn.checkIn();
            a = walkIn;
        }
        appointments.put(id, a);
        patient.addAppointment(a);
        Contract.ensure(patient.getAppointments().size() == before + 1, "appointment added");
        Contract.ensure(a.getType() == type && a.getStatus() == AppointmentStatus.CONFIRMED, "type and status correct");
        return a;
    }

    /*
     * context LHMSystem::reviewHistoryAndAllergies(patientId : String) : Sequence(Allergy)
     * pre:  self.patients->exists(p | p.personId = patientId)
     * post: result->asSet() =
     *       self.patients->any(p | p.personId = patientId).medicalRecord.allergies->asSet()
     */
    public List<Allergy> reviewHistoryAndAllergies(String patientId) {
        Patient p = patients.get(patientId);
        Contract.require(p != null, "patient must exist");
        return p.getMedicalRecord().getAllergies();
    }

    /*
     * context LHMSystem::allocatePractitioner(appointmentId : String) : Practitioner
     * pre:  self.appointments->exists(a | a.appointmentId = appointmentId)
     * post: let ap : Appointment = self.appointments->any(a | a.appointmentId = appointmentId) in
     *       (not result.oclIsUndefined()) implies
     *       (ap.practitioner = result and result.isAvailable@pre())
     */
    public Optional<Practitioner> allocatePractitioner(String appointmentId) {
        Appointment a = appointments.get(appointmentId);
        Contract.require(a != null, "appointment must exist");
        for (Practitioner p : practitioners.values()) {          // loop: each candidate until one is available
            if (p.isAvailable()) {
                a.allocate(p);
                if (a.getPatient().getContactPractitioner() == null) a.getPatient().setContactPractitioner(p);
                Contract.ensure(a.getPractitioner() == p, "appointment has its practitioner");
                return Optional.of(p);
            }
        }
        return Optional.empty();                                  // none available: caller offers nextAvailableSlot()
    }

    /** The next slot offered when nobody is available (simple rule: 09:00 tomorrow). */
    public LocalDateTime nextAvailableSlot() { return LocalDate.now().plusDays(1).atTime(9, 0); }

    /*
     * context LHMSystem::startTreatmentCourse(patientId : String, practitionerId : String, duration : Integer) : TreatmentCourse
     * pre:  self.patients->exists(p | p.personId = patientId) and duration > 0
     * pre:  self.practitioners->exists(p | p.staffId = practitionerId)
     * post: result.status = CourseStatus::PENDING and result.items->isEmpty()
     * post: result.assignments->size() = 1 and self.courses->includes(result)
     */
    public TreatmentCourse startTreatmentCourse(String patientId, String practitionerId, int duration) {
        return startTreatmentCourse(patientId, practitionerId, duration, null);
    }

    /*
     * Same as above, and also links the appointment that "starts" the course (Assignment 1 association).
     * context LHMSystem::startTreatmentCourse(patientId : String, practitionerId : String,
     *                                         duration : Integer, appointmentId : String) : TreatmentCourse
     * pre:  appointmentId <> null implies self.appointments->exists(a | a.appointmentId = appointmentId)
     * post: appointmentId <> null implies result.appointment.appointmentId = appointmentId
     */
    public TreatmentCourse startTreatmentCourse(String patientId, String practitionerId, int duration, String appointmentId) {
        Patient patient = patients.get(patientId);
        Contract.require(patient != null, "patient must exist");
        Contract.require(duration > 0, "duration must be > 0");
        Practitioner practitioner = practitioners.get(practitionerId);
        Contract.require(practitioner != null, "practitioner must exist");
        TreatmentCourse c = new TreatmentCourse(String.format("CRS%03d", ++courseCounter), patient, duration);
        c.assignPractitioner(practitioner, "KEY");
        if (appointmentId != null) {
            Appointment ap = appointments.get(appointmentId);
            Contract.require(ap != null, "appointment must exist");
            c.linkAppointment(ap);
        }
        courses.put(c.getCourseId(), c);
        patient.addCourse(c);
        Contract.ensure(c.getStatus() == CourseStatus.PENDING && c.getItems().isEmpty(), "new course is an empty PENDING course");
        Contract.ensure(c.getAssignments().size() == 1 && courses.containsValue(c), "course has one assignment and is stored");
        return c;
    }

    /*
     * context LHMSystem::addItem(courseId : String, item : TreatmentItem)
     * pre:  let c : TreatmentCourse = self.courses->any(x | x.courseId = courseId) in
     *       c.status = CourseStatus::PENDING and not item.oclIsUndefined()
     * post: let c : TreatmentCourse = self.courses->any(x | x.courseId = courseId) in
     *       c.items->size() = c.items@pre->size() + 1
     */
    public void addItem(String courseId, TreatmentItem item) {
        TreatmentCourse c = courses.get(courseId);
        Contract.require(c != null, "course must exist");
        Contract.require(item != null, "item must not be null");
        int before = c.getItems().size();
        c.addItem(item);
        Contract.ensure(c.getItems().size() == before + 1, "item added");
    }

    /*
     * context LHMSystem::estimateCost(courseId : String) : CostEstimate
     * pre:  let c : TreatmentCourse = self.courses->any(x | x.courseId = courseId) in
     *       c.items->notEmpty()
     * post: let c : TreatmentCourse = self.courses->any(x | x.courseId = courseId) in
     *       result.baseAmount = c.items->collect(i | i.calculateCost())->sum()
     *       and result.total = result.baseAmount + result.surcharge
     *       and c.estimates->size() = c.estimates@pre->size() + 1
     *       and c.estimates->last() = result
     * post: let c : TreatmentCourse = self.courses->any(x | x.courseId = courseId) in
     *       let p : InsurancePolicy = c.patient.insurancePolicy in
     *       ((not p.oclIsUndefined() and p.verify()) implies
     *            (result.surcharge = result.baseAmount * p.surchargeRate and c.fundedBy = p))
     *       and ((p.oclIsUndefined() or not p.verify()) implies result.surcharge = 0)
     */
    public CostEstimate estimateCost(String courseId) {
        TreatmentCourse c = courses.get(courseId);
        Contract.require(c != null, "course must exist");
        Contract.require(!c.getItems().isEmpty(), "course needs at least one item");
        int before = c.getEstimates().size();
        double base = c.calculateCost();
        double surcharge = 0.0;
        Patient patient = c.getPatient();
        if (patient.isInsured() && patient.getInsurancePolicy().verify()) {      // extend: Verify Insurance
            surcharge = patient.getInsurancePolicy().calculateSurcharge(base);
            c.fundBy(patient.getInsurancePolicy());                              // policy funds the course
        } else {
            base = c.calculateSelfPayCost(base);                                  // self-pay: base cost only
        }
        CostEstimate estimate = new CostEstimate(String.format("EST%03d", ++estimateCounter), base, surcharge);
        c.addEstimate(estimate);
        double expected = c.getItems().stream().mapToDouble(TreatmentItem::calculateCost).sum();
        Contract.ensure(Math.abs(estimate.getBaseAmount() - expected) < 0.0001, "base = sum of item costs");
        Contract.ensure(Math.abs(estimate.getTotal() - (estimate.getBaseAmount() + estimate.getSurcharge())) < 0.0001, "total = base + surcharge");
        Contract.ensure(c.getEstimates().size() == before + 1 && c.getLatestEstimate() == estimate, "estimate recorded");
        return estimate;
    }

    /*
     * context LHMSystem::verifyInsurance(policyNumber : String) : Real
     * pre:  policyNumber <> null and policyNumber <> ''
     * post: let v : Set(Patient) = self.patients->select(p | not p.insurancePolicy.oclIsUndefined()
     *           and p.insurancePolicy.policyNumber = policyNumber and p.insurancePolicy.verify())->asSet() in
     *       result = if v->isEmpty() then 0.0 else v->any(true).insurancePolicy.surchargeRate endif
     */
    public double verifyInsurance(String policyNumber) {
        Contract.require(policyNumber != null && !policyNumber.isBlank(), "policyNumber must not be blank");
        for (Patient p : patients.values()) {
            InsurancePolicy policy = p.getInsurancePolicy();
            if (policy != null && policy.getPolicyNumber().equals(policyNumber) && policy.verify()) {
                return policy.getSurchargeRate();
            }
        }
        return 0.0;
    }

    /*
     * context LHMSystem::confirmEstimate(courseId : String)
     * pre:  let c : TreatmentCourse = self.courses->any(x | x.courseId = courseId) in
     *       c.status = CourseStatus::PENDING and c.estimates->notEmpty() and c.assignments->notEmpty()
     * post: let c : TreatmentCourse = self.courses->any(x | x.courseId = courseId) in
     *       c.status = CourseStatus::ACTIVE and c.estimates->last().agreed
     */
    public void confirmEstimate(String courseId) {
        TreatmentCourse c = courses.get(courseId);
        Contract.require(c != null, "course must exist");
        Contract.require(c.getStatus() == CourseStatus.PENDING, "course must be PENDING");
        Contract.require(c.getLatestEstimate() != null, "course must have an estimate");
        Contract.require(!c.getAssignments().isEmpty(), "course needs a practitioner");
        c.getLatestEstimate().agree();
        c.confirm();
        Contract.ensure(c.getStatus() == CourseStatus.ACTIVE && c.getLatestEstimate().isAgreed(), "course ACTIVE and estimate agreed");
    }

    /*
     * context LHMSystem::cancelCourse(courseId : String)
     * pre:  let c : TreatmentCourse = self.courses->any(x | x.courseId = courseId) in
     *       c.status = CourseStatus::PENDING
     * post: let c : TreatmentCourse = self.courses->any(x | x.courseId = courseId) in
     *       c.status = CourseStatus::CANCELLED
     */
    public void cancelCourse(String courseId) {
        TreatmentCourse c = courses.get(courseId);
        Contract.require(c != null, "course must exist");
        Contract.require(c.getStatus() == CourseStatus.PENDING, "only a PENDING course can be cancelled");
        c.cancel();
        Contract.ensure(c.getStatus() == CourseStatus.CANCELLED, "course CANCELLED");
    }

    /*
     * context LHMSystem::referToOtherHospital(courseId : String, hospital : String) : Referral
     * pre:  let c : TreatmentCourse = self.courses->any(x | x.courseId = courseId) in
     *       c.status = CourseStatus::PENDING
     *       and self.hospitals->exists(h | h.name = hospital and h.acceptReferral())
     * post: let c : TreatmentCourse = self.courses->any(x | x.courseId = courseId) in
     *       c.status = CourseStatus::REFERRED and c.referral = result and result.submitted
     */
    public Referral referToOtherHospital(String courseId, String hospital) {
        TreatmentCourse c = courses.get(courseId);
        Contract.require(c != null, "course must exist");
        OtherHospital h = hospitals.get(hospital);
        Contract.require(h != null, "hospital must be known");
        Contract.require(c.getStatus() == CourseStatus.PENDING, "only a PENDING course can be referred");
        Contract.require(h.acceptReferral(), "the hospital must accept referrals");
        Referral r = new Referral(String.format("REF%03d", ++referralCounter), c, h, "Treatment not available at LHM");
        r.submit();
        c.refer(r);
        Contract.ensure(c.getStatus() == CourseStatus.REFERRED && c.getReferral() == r && r.isSubmitted(), "course referred");
        return r;
    }

    /*
     * context LHMSystem::sendNotification(courseId : String, kind : String)
     * pre:  let c : TreatmentCourse = self.courses->any(x | x.courseId = courseId) in
     *       not c.oclIsUndefined() and Set{'confirmation','referral'}->includes(kind)
     * pre:  let c : TreatmentCourse = self.courses->any(x | x.courseId = courseId) in
     *       (kind = 'confirmation' implies c.status = CourseStatus::ACTIVE)
     *       and (kind = 'referral' implies c.status = CourseStatus::REFERRED)
     * post: self.notifications->size() = self.notifications@pre->size() + 1
     */
    public void sendNotification(String courseId, String kind) {
        TreatmentCourse c = courses.get(courseId);
        Contract.require(c != null, "course must exist");
        Contract.require(KIND_CONFIRMATION.equals(kind) || KIND_REFERRAL.equals(kind), "kind must be confirmation or referral");
        Patient patient = c.getPatient();
        NotificationGateway primary = Patient.CHANNEL_EMAIL.equals(patient.getPreferredChannel()) ? emailGateway : smsGateway;
        NotificationGateway other = primary == emailGateway ? smsGateway : emailGateway;
        Notification n;
        if (KIND_CONFIRMATION.equals(kind)) {
            Contract.require(c.getStatus() == CourseStatus.ACTIVE, "a confirmation needs an ACTIVE course");
            n = new ConfirmationNotification(primary, c.getTotalCost());
        } else {
            Contract.require(c.getStatus() == CourseStatus.REFERRED, "a referral notice needs a REFERRED course");
            n = new ReferralNotification(primary, c.getReferral().getHospital().getName());
        }
        int before = notifications.size();
        if (!n.send(c)) {            // risk R5 mitigation: resend through the other channel
            n.setGateway(other);
            n.send(c);
        }
        notifications.add(n);
        Contract.ensure(notifications.size() == before + 1, "one more notification");
    }

    /*
     * context LHMSystem::listTreatmentCourses() : Sequence(TreatmentCourse)
     * post: result->asSet() = self.courses->asSet()
     */
    public List<TreatmentCourse> listTreatmentCourses() {
        return Collections.unmodifiableList(new ArrayList<>(courses.values()));
    }
}

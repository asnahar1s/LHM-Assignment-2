/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The central object of the use case. It owns its items, estimates and assignments. */
public class TreatmentCourse {
    private final String courseId;
    private final Patient patient;                                        // exactly 1
    private final LocalDate startDate = LocalDate.now();
    private int expectedDuration;
    private LocalDate completionDate;                                     // null until COMPLETED
    private CourseStatus status = CourseStatus.PENDING;
    private final List<TreatmentItem> items = new ArrayList<>();          // 0..* (1..* once estimated)
    private final List<CostEstimate> estimates = new ArrayList<>();       // 0..* (1..* once estimated)
    private final List<CourseAssignment> assignments = new ArrayList<>(); // 1..* once ACTIVE
    private Referral referral;                                            // 0..1
    private Appointment appointment;                                      // 0..1 (the appointment that "starts" this course)
    private InsurancePolicy fundedBy;                                     // 0..1 (the policy that funds this course)

    public TreatmentCourse(String courseId, Patient patient, int expectedDuration) {
        Contract.require(courseId != null && !courseId.isBlank(), "courseId must not be blank");
        Contract.require(patient != null, "a course needs a patient");
        Contract.require(expectedDuration > 0, "duration must be > 0");
        this.courseId = courseId;
        this.patient = patient;
        this.expectedDuration = expectedDuration;
        checkInvariants();
    }

    public String getCourseId() { return courseId; }
    public Patient getPatient() { return patient; }
    public LocalDate getStartDate() { return startDate; }
    public int getExpectedDuration() { return expectedDuration; }
    public LocalDate getCompletionDate() { return completionDate; }
    public CourseStatus getStatus() { return status; }
    public List<TreatmentItem> getItems() { return Collections.unmodifiableList(items); }
    public List<CostEstimate> getEstimates() { return Collections.unmodifiableList(estimates); }
    public List<CourseAssignment> getAssignments() { return Collections.unmodifiableList(assignments); }
    public Referral getReferral() { return referral; }
    public Appointment getAppointment() { return appointment; }
    public InsurancePolicy getFundedBy() { return fundedBy; }

    /**
     * Assignment 1: Appointment "starts" TreatmentCourse.
     * context TreatmentCourse::linkAppointment(a : Appointment)
     * pre:  a->notEmpty() and a.patient = self.patient and a.course->isEmpty() and self.status = CourseStatus::PENDING
     * post: self.appointment = a and a.course = self
     */
    public void linkAppointment(Appointment a) {
        Contract.require(a != null, "appointment must not be null");
        Contract.require(a.getPatient() == patient, "the appointment must belong to the course's patient");
        Contract.require(a.getCourse() == null, "the appointment already started a course");
        Contract.require(status == CourseStatus.PENDING, "an appointment can only be linked while PENDING");
        this.appointment = a;
        a.setCourse(this);
        Contract.ensure(appointment == a && a.getCourse() == this, "appointment linked on both sides");
    }

    /**
     * Assignment 1: InsurancePolicy funds TreatmentCourse (0..1 to 0..*).
     * context TreatmentCourse::fundBy(p : InsurancePolicy)
     * pre:  p->notEmpty() and p.verify()
     * post: self.fundedBy = p
     */
    public void fundBy(InsurancePolicy p) {
        Contract.require(p != null && p.verify(), "only a verified policy can fund a course");
        this.fundedBy = p;
    }

    public CostEstimate getLatestEstimate() { return estimates.isEmpty() ? null : estimates.get(estimates.size() - 1); }
    public double getTotalCost() { return estimates.isEmpty() ? 0.0 : getLatestEstimate().getTotal(); }

    public Practitioner getKeyPractitioner() {
        for (CourseAssignment a : assignments) if ("KEY".equals(a.getRole())) return a.getPractitioner();
        return null;
    }

    public void addItem(TreatmentItem item) {
        Contract.require(item != null, "item must not be null");
        Contract.require(status == CourseStatus.PENDING, "items can only be added while PENDING");
        items.add(item);
        checkInvariants();
    }

    public void changeDuration(int days) {
        Contract.require(status == CourseStatus.PENDING, "duration can only change while PENDING");
        Contract.require(days > 0, "duration must be > 0");
        expectedDuration = days;
        checkInvariants();
    }

    /** The base cost: the sum of what every item costs. */
    public double calculateCost() {
        return items.stream().mapToDouble(TreatmentItem::calculateCost).sum();
    }

    /** An uninsured patient pays the base cost without a surcharge. */
    public double calculateSelfPayCost(double baseCost) {
        Contract.require(baseCost >= 0, "baseCost must be >= 0");
        return baseCost;
    }

    public void addEstimate(CostEstimate estimate) {
        Contract.require(estimate != null, "estimate must not be null");
        Contract.require(status == CourseStatus.PENDING, "estimates can only be added while PENDING");
        Contract.require(!items.isEmpty(), "a course needs at least one item before it is estimated");
        estimates.add(estimate);
        checkInvariants();
    }

    public void assignPractitioner(Practitioner practitioner, String role) {
        CourseAssignment assignment = new CourseAssignment(practitioner, this, role);
        assignments.add(assignment);
        practitioner.addAssignment(assignment);
        checkInvariants();
    }

    public void confirm() {
        Contract.require(status == CourseStatus.PENDING, "course must be PENDING");
        Contract.require(getLatestEstimate() != null && getLatestEstimate().isAgreed(), "the latest estimate must be agreed");
        Contract.require(!assignments.isEmpty(), "course needs a practitioner");
        status = CourseStatus.ACTIVE;
        checkInvariants();
    }

    public void complete() {
        Contract.require(status == CourseStatus.ACTIVE, "only an ACTIVE course can be completed");
        status = CourseStatus.COMPLETED;
        completionDate = LocalDate.now();
        checkInvariants();
    }

    public void cancel() {
        Contract.require(status == CourseStatus.PENDING, "only a PENDING course can be cancelled");
        status = CourseStatus.CANCELLED;
        checkInvariants();
    }

    public void refer(Referral referral) {
        Contract.require(referral != null, "referral must not be null");
        Contract.require(status == CourseStatus.PENDING, "only a PENDING course can be referred");
        this.referral = referral;
        status = CourseStatus.REFERRED;
        checkInvariants();
    }

    /** OCL invariants of this class. */
    private void checkInvariants() {
        // inv: self.expectedDuration > 0
        Contract.invariant(expectedDuration > 0, "expectedDuration > 0");
        // inv: self.items->forAll(i | i.calculateCost() >= 0)
        Contract.invariant(items.stream().allMatch(i -> i.calculateCost() >= 0), "every item cost >= 0");
        // inv: self.estimates->notEmpty() implies self.items->notEmpty()
        Contract.invariant(estimates.isEmpty() || !items.isEmpty(), "an estimate needs items");
        // inv: self.status = ACTIVE implies (self.assignments->notEmpty() and self.estimates->last().agreed)
        Contract.invariant(status != CourseStatus.ACTIVE
                || (!assignments.isEmpty() && getLatestEstimate() != null && getLatestEstimate().isAgreed()),
                "ACTIVE needs a practitioner and an agreed estimate");
        // inv: self.status = REFERRED implies self.referral->notEmpty()
        Contract.invariant(status != CourseStatus.REFERRED || referral != null, "REFERRED needs a referral");
        // inv: self.status = COMPLETED implies self.completionDate->notEmpty()
        Contract.invariant(status != CourseStatus.COMPLETED || completionDate != null, "COMPLETED needs a completion date");
    }
}

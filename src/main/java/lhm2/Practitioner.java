/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Practitioner extends Person {
    private final String staffId;
    private final String speciality;
    private final int maxActiveCourses;
    private final List<CourseAssignment> assignments = new ArrayList<>(); // 0..*

    public Practitioner(String personId, String name, LocalDate dob, String phone, String email,
                        String staffId, String speciality, int maxActiveCourses) {
        super(personId, name, dob, phone, email);
        Contract.require(staffId != null && !staffId.isBlank(), "staffId must not be blank");
        Contract.require(maxActiveCourses > 0, "maxActiveCourses must be > 0");
        this.staffId = staffId;
        this.speciality = speciality;
        this.maxActiveCourses = maxActiveCourses;
    }

    public String getStaffId() { return staffId; }
    public String getSpeciality() { return speciality; }

    public void addAssignment(CourseAssignment assignment) {
        Contract.require(assignment != null, "assignment must not be null");
        assignments.add(assignment);
    }

    public List<CourseAssignment> getAssignments() { return Collections.unmodifiableList(assignments); }

    public long activeCourseCount() {
        return assignments.stream().filter(a -> a.getCourse().getStatus() == CourseStatus.ACTIVE).count();
    }

    /** Available means: has room for another ACTIVE course. */
    public boolean isAvailable() { return activeCourseCount() < maxActiveCourses; }

    @Override
    public String getRole() { return "Practitioner"; }
}

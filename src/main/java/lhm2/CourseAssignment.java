/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDate;

/** Association class between Practitioner and TreatmentCourse (holds the role and the date). */
public class CourseAssignment {
    private final Practitioner practitioner;
    private final TreatmentCourse course;
    private final String role;           // for example KEY
    private final LocalDate assignedDate = LocalDate.now();

    public CourseAssignment(Practitioner practitioner, TreatmentCourse course, String role) {
        Contract.require(practitioner != null, "assignment needs a practitioner");
        Contract.require(course != null, "assignment needs a course");
        Contract.require(role != null && !role.isBlank(), "role must not be blank");
        this.practitioner = practitioner;
        this.course = course;
        this.role = role;
    }

    public Practitioner getPractitioner() { return practitioner; }
    public TreatmentCourse getCourse() { return course; }
    public String getRole() { return role; }
    public LocalDate getAssignedDate() { return assignedDate; }
}

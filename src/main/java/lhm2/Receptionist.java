/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDate;

/** The primary actor of the use case. */
public class Receptionist extends Person {
    private final String employeeId;
    private boolean loggedIn = false;

    public Receptionist(String personId, String name, LocalDate dob, String phone, String email, String employeeId) {
        super(personId, name, dob, phone, email);
        Contract.require(employeeId != null && !employeeId.isBlank(), "employeeId must not be blank");
        this.employeeId = employeeId;
    }

    public String getEmployeeId() { return employeeId; }

    /** Simplified log-in (real authentication is outside the scope of this use case). */
    public boolean login() { loggedIn = true; return true; }
    public void logout() { loggedIn = false; }
    public boolean isLoggedIn() { return loggedIn; }

    @Override
    public String getRole() { return "Receptionist"; }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDate;

/** Anyone who takes part in the system. Abstract: only its children can be created. */
public abstract class Person {
    private final String personId;
    private final String name;
    private final LocalDate dateOfBirth;
    private final String phone;   // may be null
    private final String email;   // may be null

    protected Person(String personId, String name, LocalDate dateOfBirth, String phone, String email) {
        Contract.require(personId != null && !personId.isBlank(), "personId must not be blank");
        Contract.require(name != null && !name.isBlank(), "name must not be blank");
        Contract.require(dateOfBirth != null && !dateOfBirth.isAfter(LocalDate.now()),
                "date of birth must not be in the future");
        this.personId = personId;
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.phone = (phone == null || phone.isBlank()) ? null : phone.trim();
        this.email = (email == null || email.isBlank()) ? null : email.trim();
    }

    public String getPersonId() { return personId; }
    public String getName() { return name; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public boolean hasContact() { return phone != null || email != null; }

    public String getContactDetails() {
        if (phone != null && email != null) return phone + " / " + email;
        return phone != null ? phone : (email != null ? email : "");
    }

    /** Each child answers differently (polymorphism). */
    public abstract String getRole();

    @Override
    public String toString() { return getRole() + " " + name + " (" + personId + ")"; }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PersonTest {
    private final LocalDate dob = LocalDate.of(2000, 1, 1);

    @Test
    void contactDetailsShowPhoneAndEmail() {
        assertEquals("0207111 / ann@x.com", new Patient("P1", "Ann", dob, "0207111", "ann@x.com").getContactDetails());
    }

    @Test
    void contactDetailsPhoneOnly() {
        assertEquals("0207222", new Patient("P2", "Bo", dob, "0207222", null).getContactDetails());
    }

    @Test
    void contactDetailsEmailOnly() {
        assertEquals("cy@x.com", new Patient("P3", "Cy", dob, null, "cy@x.com").getContactDetails());
    }

    @Test
    void blankPhoneIsTreatedAsMissing() {
        Patient p = new Patient("P4", "Di", dob, "  ", "di@x.com");
        assertNull(p.getPhone());
        assertTrue(p.hasContact());
    }

    @Test
    void patientWithNoContactRejected() {
        assertThrows(Contract.PreconditionViolation.class, () -> new Patient("P5", "Ed", dob, null, null));
    }

    @Test
    void toStringShowsRoleNameAndId() {
        assertEquals("Patient Ann (P1)", new Patient("P1", "Ann", dob, "0207111", null).toString());
    }
}

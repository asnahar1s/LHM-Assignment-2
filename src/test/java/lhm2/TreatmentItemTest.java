/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class TreatmentItemTest {
    @Test
    void firstVaccineDoseIsFullPrice() {
        assertEquals(40.0, new Vaccination("V1", "Flu jab", 40, "Flu", 1).calculateCost(), 0.001);
    }

    @Test
    void doseNumberBelowOneRejected() {
        assertThrows(Contract.PreconditionViolation.class,
                () -> new Vaccination("V2", "Flu jab", 40, "Flu", 0));
    }

    @Test
    void mediumRiskOperationCosts15PercentMore() {
        assertEquals(115.0, new Operation("O1", "Op", 100, "T1", "MEDIUM").calculateCost(), 0.001);
    }

    @Test
    void genericMedicineCostsBasePrice() {
        assertEquals(50.0, new Medicine("M1", "Tablets", 50, "1 x daily", "GENERIC").calculateCost(), 0.001);
    }

    @Test
    void unknownTabletTypeRejected() {
        assertThrows(Contract.PreconditionViolation.class,
                () -> new Medicine("M2", "Tablets", 50, "1 x daily", "LIQUID"));
    }
}

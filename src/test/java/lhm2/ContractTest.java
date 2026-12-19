/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ContractTest {
    @Test
    void requireThrowsPreconditionViolation() {
        Contract.PreconditionViolation e = assertThrows(Contract.PreconditionViolation.class,
                () -> Contract.require(false, "x"));
        assertTrue(e.getMessage().startsWith("PRE-CONDITION FAILED"));
    }

    @Test
    void ensureThrowsPostconditionViolation() {
        Contract.PostconditionViolation e = assertThrows(Contract.PostconditionViolation.class,
                () -> Contract.ensure(false, "x"));
        assertTrue(e.getMessage().startsWith("POST-CONDITION FAILED"));
    }

    @Test
    void invariantThrowsInvariantViolation() {
        Contract.InvariantViolation e = assertThrows(Contract.InvariantViolation.class,
                () -> Contract.invariant(false, "x"));
        assertTrue(e.getMessage().startsWith("INVARIANT FAILED"));
    }

    @Test
    void trueConditionsDoNothing() {
        assertDoesNotThrow(() -> {
            Contract.require(true, "x");
            Contract.ensure(true, "x");
            Contract.invariant(true, "x");
        });
    }
}

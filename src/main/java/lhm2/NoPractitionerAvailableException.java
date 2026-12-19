/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDateTime;

/** Thrown by the use case when nobody is free (sequence diagram: [none available] nextSlot). */
public class NoPractitionerAvailableException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final LocalDateTime nextSlot;

    public NoPractitionerAvailableException(LocalDateTime nextSlot) {
        super("No practitioner is available now. Next available slot: " + nextSlot);
        this.nextSlot = nextSlot;
    }

    public LocalDateTime getNextSlot() { return nextSlot; }
}

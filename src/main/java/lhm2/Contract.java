/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

/** Tiny helper that turns OCL rules into Java checks (Design by Contract). */
public final class Contract {
    private Contract() { }

    public static class PreconditionViolation extends RuntimeException {
        private static final long serialVersionUID = 1L;
        public PreconditionViolation(String m) { super("PRE-CONDITION FAILED: " + m); }
    }
    public static class PostconditionViolation extends RuntimeException {
        private static final long serialVersionUID = 1L;
        public PostconditionViolation(String m) { super("POST-CONDITION FAILED: " + m); }
    }
    public static class InvariantViolation extends RuntimeException {
        private static final long serialVersionUID = 1L;
        public InvariantViolation(String m) { super("INVARIANT FAILED: " + m); }
    }

    public static void require(boolean condition, String message) {
        if (!condition) throw new PreconditionViolation(message);
    }
    public static void ensure(boolean condition, String message) {
        if (!condition) throw new PostconditionViolation(message);
    }
    public static void invariant(boolean condition, String message) {
        if (!condition) throw new InvariantViolation(message);
    }
}

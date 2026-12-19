/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

public class Allergy {
    private final String substance;
    private final String severity; // MILD, MODERATE or SEVERE

    public Allergy(String substance, String severity) {
        Contract.require(substance != null && !substance.isBlank(), "allergy substance must not be blank");
        Contract.require("MILD".equals(severity) || "MODERATE".equals(severity) || "SEVERE".equals(severity),
                "severity must be MILD, MODERATE or SEVERE");
        this.substance = substance;
        this.severity = severity;
    }

    public String getSubstance() { return substance; }
    public String getSeverity() { return severity; }

    @Override
    public String toString() { return substance + " (" + severity + ")"; }
}

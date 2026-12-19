/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

/** The external insurance company that issues policies. */
public class Insurer {
    private final String insurerName;

    public Insurer(String insurerName) {
        Contract.require(insurerName != null && !insurerName.isBlank(), "insurerName must not be blank");
        this.insurerName = insurerName;
    }

    public String getInsurerName() { return insurerName; }
}

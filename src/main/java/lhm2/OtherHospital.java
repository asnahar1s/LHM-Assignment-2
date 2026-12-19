/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

public class OtherHospital {
    private final String hospitalId;
    private final String name;
    private final boolean accepting;

    public OtherHospital(String hospitalId, String name, boolean accepting) {
        Contract.require(hospitalId != null && !hospitalId.isBlank(), "hospitalId must not be blank");
        Contract.require(name != null && !name.isBlank(), "hospital name must not be blank");
        this.hospitalId = hospitalId;
        this.name = name;
        this.accepting = accepting;
    }

    public String getHospitalId() { return hospitalId; }
    public String getName() { return name; }

    /** Simulates the external hospital answering a referral request. */
    public boolean acceptReferral() { return accepting; }
}

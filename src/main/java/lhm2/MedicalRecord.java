/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Owned by exactly one Patient (composition 1 to 1); owns its Allergies (1 to 0..*). */
public class MedicalRecord {
    private final String recordId;
    private String history = "";
    private final List<Allergy> allergies = new ArrayList<>();

    public MedicalRecord(String recordId) {
        Contract.require(recordId != null && !recordId.isBlank(), "recordId must not be blank");
        this.recordId = recordId;
    }

    public String getRecordId() { return recordId; }
    public String getHistory() { return history; }

    public void addEntry(String entry) {
        Contract.require(entry != null && !entry.isBlank(), "history entry must not be blank");
        history = history.isEmpty() ? entry : history + "; " + entry;
    }

    public void addAllergy(Allergy allergy) {
        Contract.require(allergy != null, "allergy must not be null");
        allergies.add(allergy);
    }

    public List<Allergy> getAllergies() { return Collections.unmodifiableList(allergies); }
}

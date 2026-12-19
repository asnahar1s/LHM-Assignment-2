/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Made-up data for the demonstration and for the tests. */
public final class SeedData {
    private SeedData() { }

    public static LHMSystem load() {
        LHMSystem sys = new LHMSystem();

        sys.addPractitioner(new Practitioner("P-DOC1", "Dr Smith", LocalDate.of(1975, 3, 2), "0201000001", "smith@lhm.example", "DOC1", "General", 2));
        sys.addPractitioner(new Practitioner("P-DOC2", "Dr Jones", LocalDate.of(1980, 7, 9), "0201000002", "jones@lhm.example", "DOC2", "Orthodontics", 1));

        sys.addHospital(new OtherHospital("H001", "City General Hospital", true));
        sys.addHospital(new OtherHospital("H002", "North Clinic", false));

        Insurer safeLife = new Insurer("SafeLife Insurance");

        Patient ali = new Patient("PAT900", "Ali Khan", LocalDate.of(1990, 5, 17), "0207000900", "ali@example.com");
        ali.setPreferredChannel(Patient.CHANNEL_EMAIL);
        ali.getMedicalRecord().addEntry("Filling 2022");
        ali.getMedicalRecord().addAllergy(new Allergy("Penicillin", "SEVERE"));
        ali.setInsurancePolicy(new InsurancePolicy("POL-1001", 5000, 0.10, safeLife));   // valid policy, 10% surcharge
        sys.addPatient(ali);

        Patient sara = new Patient("PAT901", "Sara Lee", LocalDate.of(2001, 2, 3), "0207000901", "sara@example.com");
        sara.setPreferredChannel(Patient.CHANNEL_SMS);
        sara.getMedicalRecord().addEntry("Check-up 2024");
        sys.addPatient(sara);                                                              // not insured

        Patient omar = new Patient("PAT902", "Omar Fake", LocalDate.of(1985, 8, 8), "0207000902", "omar@example.com");
        omar.setPreferredChannel(Patient.CHANNEL_SMS);
        omar.setInsurancePolicy(new InsurancePolicy("POL-9999", 0, 0.10, safeLife));      // no cover left: verify() is false
        sys.addPatient(omar);

        Patient lina = new Patient("PAT903", "Lina Noor", LocalDate.of(1995, 11, 21), null, "lina@example.com");
        lina.setPreferredChannel(Patient.CHANNEL_SMS);                                     // prefers SMS but has no phone
        sys.addPatient(lina);

        return sys;
    }

    public static Receptionist newReceptionist() {
        return new Receptionist("R-001", "Rita Hall", LocalDate.of(1992, 4, 12), "0201000100", "rita@lhm.example", "E100");
    }

    /** Three items worth 200.00 in total: Consultation 50 + Operation (LOW risk) 100 + Medicine (GENERIC) 50. */
    public static List<TreatmentItem> standardItems() {
        List<TreatmentItem> items = new ArrayList<>();
        items.add(new Consultation("IT-C1", "Initial consultation", 50, "Check-up"));
        items.add(new Operation("IT-O1", "Minor operation", 100, "Theatre 1", "LOW"));
        items.add(new Medicine("IT-M1", "Antibiotic course", 50, "2 x daily", "GENERIC"));
        return items;
    }
}

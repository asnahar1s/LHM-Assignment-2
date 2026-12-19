/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm2;

import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Receptionist rita = SeedData.newReceptionist();
        rita.login();

        LHMSystem sys = SeedData.load();
        StartTreatmentCourseUseCase uc = new StartTreatmentCourseUseCase(sys, rita);

        System.out.println("=== 1. Main scenario: uninsured patient agrees (SMS) ===");
        show(uc.execute("PAT901", null, null, null, AppointmentType.WALK_IN, 5, SeedData.standardItems(), null, true));

        System.out.println("=== 2. Alt 1: new patient is registered first (email) ===");
        show(uc.execute(null, "Nina Park", LocalDate.of(1999, 9, 9), "nina@example.com",
                AppointmentType.ONLINE, 3, SeedData.standardItems(), null, true));

        System.out.println("=== 3. Alt 6.1: insured patient with a valid policy pays a surcharge (email) ===");
        show(uc.execute("PAT900", null, null, null, AppointmentType.ONLINE, 4, SeedData.standardItems(), null, true));

        System.out.println("=== 4. Sequence diagram [none available]: every practitioner is busy ===");
        try {
            uc.execute("PAT902", null, null, null, AppointmentType.WALK_IN, 2, SeedData.standardItems(), null, true);
        } catch (NoPractitionerAvailableException e) {
            System.out.println("  " + e.getMessage());
        }

        System.out.println("=== 5. Alt 6.1 with an invalid policy: no surcharge (fresh system) ===");
        LHMSystem s5 = SeedData.load();
        show(new StartTreatmentCourseUseCase(s5, rita).execute("PAT902", null, null, null,
                AppointmentType.WALK_IN, 2, SeedData.standardItems(), null, true));

        System.out.println("=== 6. Alt 8.1: patient does not agree -> cancelled (fresh system) ===");
        LHMSystem s6 = SeedData.load();
        show(new StartTreatmentCourseUseCase(s6, rita).execute("PAT901", null, null, null,
                AppointmentType.WALK_IN, 2, SeedData.standardItems(), null, false));

        System.out.println("=== 7. Alt 5.1: treatment not available here -> referred (fresh system) ===");
        LHMSystem s7 = SeedData.load();
        show(new StartTreatmentCourseUseCase(s7, rita).execute("PAT901", null, null, null,
                AppointmentType.WALK_IN, 2, SeedData.standardItems(), "City General Hospital", true));
        s7.getNotifications().forEach(n -> System.out.println("  " + describe(n)));

        System.out.println("=== 8. Bridge pattern: SMS fails (no phone), so email is used instead ===");
        LHMSystem s8 = SeedData.load();
        show(new StartTreatmentCourseUseCase(s8, rita).execute("PAT903", null, null, null,
                AppointmentType.ONLINE, 2, SeedData.standardItems(), null, true));
        s8.getNotifications().forEach(n -> System.out.println("  " + describe(n)));

        System.out.println("=== Notifications sent in scenarios 1 to 3 ===");
        sys.getNotifications().forEach(n -> System.out.println("  " + describe(n)));

        System.out.println("=== 9. Polymorphism: each item works out its own cost ===");
        List<TreatmentItem> items = List.of(
                new Consultation("C", "Consultation", 50, "-"),
                new Operation("O", "High-risk operation", 100, "Theatre 2", "HIGH"),
                new Vaccination("V", "Flu jab (dose 2)", 40, "Flu", 2),
                new Medicine("M", "Branded tablets", 50, "1 x daily", "BRANDED"));
        for (TreatmentItem item : items) {
            System.out.printf("  %-22s %-13s base=%6.2f -> cost=%6.2f%n",
                    item.getDescription(), item.getClass().getSimpleName(), item.getBaseCost(), item.calculateCost());
        }

        System.out.println("=== 10. OCL in action: breaking rules on purpose ===");
        try {
            sys.addItem("CRS001", new Consultation("X", "Add after confirmation", 10, "-"));
        } catch (RuntimeException e) {
            System.out.println("  Caught: " + e.getMessage());
        }
        try {
            new Consultation("X", "Negative price", -5, "-");
        } catch (RuntimeException e) {
            System.out.println("  Caught: " + e.getMessage());
        }
    }

    private static String describe(Notification n) {
        return n.getGateway().getClass().getSimpleName() + " -> " + n.getRecipient().getName()
                + " (delivered=" + n.isDelivered() + "): " + n.getMessage();
    }

    private static void show(TreatmentCourse c) {
        CostEstimate e = c.getLatestEstimate();
        System.out.printf("  Course %s | %s | patient=%s | key practitioner=%s | base=%.2f | surcharge=%.2f | total=%.2f%n",
                c.getCourseId(), c.getStatus(), c.getPatient().getName(),
                c.getKeyPractitioner() == null ? "none" : c.getKeyPractitioner().getName(),
                e == null ? 0.0 : e.getBaseAmount(), e == null ? 0.0 : e.getSurcharge(), c.getTotalCost());
    }
}

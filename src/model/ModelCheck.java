package model;
public class ModelCheck {
}
package model;
public class ModelCheck {
    private static int failures = 0;
    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) {
            failures++;
        }
    }
    public static void main(String[] args) {
        Resident resident = new Resident("R001", "Test Resident", "0911", "1234", "Bole");
        check("right password is accepted", resident.checkPassword("1234"));
        check("wrong password is refused", !resident.checkPassword("4321"));
        check("the stored password is a hash", !resident.getPassword().equals("1234")
                && resident.getPassword().length() == 64);
        Administrator admin = new Administrator("A001", "Admin", "0911", "admin");
        RepairWorker worker = new RepairWorker("W001", "Kebede", "0911", "work", "plumber");
        check("each role has its own role name",
                admin.getRole().equals("ADMIN") && worker.getRole().equals("WORKER"));
        ProblemReport report = new ProblemReport(1, "R001", "Bole", ProblemType.LEAKAGE, 3, 10);
        check("a new report is SUBMITTED", report.getStatus() == Status.SUBMITTED);
        report.updateStatus(Status.ASSIGNED);
        check("the status moves one step forward", report.getStatus() == Status.ASSIGNED);
        boolean refused = false;
        try {
            report.updateStatus(Status.RESOLVED);          // skipping a step
        } catch (IllegalStateException e) {
            refused = true;
        }
        check("skipping a status step is refused", refused);
        RepairAssignment assignment = new RepairAssignment("W001");
        assignment.addRecord(new MaintenanceRecord("Checked the pipe"));
        check("an assignment keeps its maintenance records", assignment.getRecords().size() == 1);
        System.out.println(failures == 0 ? "ALL MODEL CHECKS PASSED" : failures + " CHECK(S) FAILED");
    }
}
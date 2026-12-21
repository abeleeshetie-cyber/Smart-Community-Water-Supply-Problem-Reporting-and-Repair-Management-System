package database;
import model.Administrator;
import model.MaintenanceRecord;
import model.ProblemReport;
import model.ProblemType;
import model.RepairAssignment;
import model.RepairWorker;
import model.Resident;
import model.Status;
import model.User;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
// Murad: run this file to check saving and loading (needs the SQLite library).
public class DatabaseCheck {
    private static int failures = 0;
    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) {
            failures++;
        }
    }
    public static void main(String[] args) {
        File file = new File("check.db");
        file.delete();
        Database db = new Database("jdbc:sqlite:check.db");
        check("the database opens (SQLite library is added)", db.isAvailable());
        if (!db.isAvailable()) {
            return;
        }
        List<User> users = new ArrayList<>();
        users.add(new Resident("R001", "Test Resident", "0911", "1234", "Bole"));
        users.add(new Administrator("A001", "Test Admin", "0912", "admin"));
        users.add(new RepairWorker("W001", "Kebede", "0913", "work", "plumber", false));
        ProblemReport report = new ProblemReport(5, "R001", "Piassa", ProblemType.LEAKAGE, 5, 50);
        report.setAssignment(new RepairAssignment("W001"));
        report.updateStatus(Status.ASSIGNED);
        report.getAssignment().addRecord(new MaintenanceRecord("First note"));
        report.getAssignment().addRecord(new MaintenanceRecord("Second note"));
        List<ProblemReport> reports = new ArrayList<>();
        reports.add(report);
        reports.add(new ProblemReport(6, "R001", "Bole", ProblemType.NO_WATER, 2, 4));
        db.saveAll(users, reports);
        Database again = new Database("jdbc:sqlite:check.db");
 List<User> loadedUsers = again.loadUsers();
        List<ProblemReport> loadedReports = again.loadReports();
        check("3 users are loaded", loadedUsers.size() == 3);
        check("2 reports are loaded", loadedReports.size() == 2);
        User resident = null;
        RepairWorker worker = null;
        for (User u : loadedUsers) {
            if (u instanceof Resident) {
                resident = u;
            }
            if (u instanceof RepairWorker) {
                worker = (RepairWorker) u;
            }
        }
        check("the password still works after loading",
              resident != null && resident.checkPassword("1234"));
        check("the worker keeps trade and 'busy' flag",
              worker != null && worker.getTrade().equals("plumber") && !worker.isAvailable());
        ProblemReport r = loadedReports.get(0);
        check("enums come back as enums",
              r.getType() == ProblemType.LEAKAGE && r.getStatus() == Status.ASSIGNED);
        check("the assignment is saved with the report",
              r.getAssignment() != null && r.getAssignment().getWorkerId().equals("W001"));
        check("the maintenance records keep their order",
              r.getAssignment().getRecords().size() == 2
              && r.getAssignment().getRecords().get(0).getNote().equals("First note"));
        check("a report without a worker has no assignment",
              loadedReports.get(1).getAssignment() == null);
        file.delete();
        System.out.println(failures == 0 ? "ALL DATABASE CHECKS PASSED" : failures + " CHECK(S) FAILED");
    }
}

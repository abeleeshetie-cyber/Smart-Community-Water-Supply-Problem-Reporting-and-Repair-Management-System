package service;
import model.ProblemReport;
import model.ProblemType;
public class ReportServiceCheck {
    private static int failures = 0;
    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) {
            failures++;
        }
    }
    private static boolean refused(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }
    public static void main(String[] args) {
        ReportService service = new ReportService();
        ProblemReport first = service.submitReport("R001", "Bole", ProblemType.LEAKAGE, 3, 10);
        check("a valid report is saved with ID 1", first.getReportId() == 1);
        check("empty location is refused",
                refused(() -> service.submitReport("R001", " ", ProblemType.LEAKAGE, 3, 10)));
        check("severity 9 is refused",
                refused(() -> service.submitReport("R001", "Arada", ProblemType.LEAKAGE, 9, 10)));
        check("0 households is refused",
                refused(() -> service.submitReport("R001", "Arada", ProblemType.LEAKAGE, 3, 0)));
        boolean duplicate = false;
        try {
            service.submitReport("R002", "  bole ", ProblemType.LEAKAGE, 4, 5);
        } catch (DuplicateReportException e) {
            duplicate = e.getExisting() == first;
        }
        check("same place + same type is found as a duplicate", duplicate);
        check("another type at the same place is NOT a duplicate",
                service.submitReport("R002", "Bole", ProblemType.NO_WATER, 4, 5) != null);
        check("a duplicate can be forced",
                service.submitReport("R002", "Bole", ProblemType.LEAKAGE, 4, 5, true) != null);
        ReportService loaded = new ReportService();
        loaded.addReport(new ProblemReport(7, "R001", "Kality", ProblemType.NO_WATER, 2, 2));
        check("after loading, new IDs continue after the highest (8)",
                loaded.submitReport("R001", "Gerji", ProblemType.NO_WATER, 2, 2).getReportId() == 8);
        check("reports of one resident are found", service.getReportsByResident("R002").size() == 2);
        System.out.println(failures == 0 ? "ALL REPORT CHECKS PASSED" : failures + " CHECK(S) FAILED");
    }
}
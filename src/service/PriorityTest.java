package service;
import model.ProblemReport;
import model.ProblemType;
import model.Status;
import java.util.List;

public class PriorityTest {
    private static int failures = 0;
    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) {
            failures++;
        }
    }
    public static void main(String[] args) {
        PriorityCalculator calculator = new PriorityCalculator();
        StatisticsService stats = new StatisticsService();
        ProblemReport small = new ProblemReport(1, "R001", "Bole", ProblemType.LOW_PRESSURE, 1, 5);
        ProblemReport leak = new ProblemReport(2, "R002", "Piassa", ProblemType.LEAKAGE, 5, 50);
        ProblemReport done = new ProblemReport(3, "R003", "Arada", ProblemType.NO_WATER, 5, 90);
        done.updateStatus(Status.ASSIGNED);
        done.updateStatus(Status.IN_PROGRESS);
        done.updateStatus(Status.RESOLVED);
        List<ProblemReport> all = List.of(small, leak, done);
        check("score = severity x 3 + households x 0.5 + days x 2  (5x3 + 50x0.5 = 40)",
              calculator.calculate(leak) == 40.0);
        List<ProblemReport> ranked = calculator.getPrioritized(all);
        for (ProblemReport r : ranked) {
            System.out.println("   Report " + r.getReportId() + " score " + r.getPriorityScore());
        }
        check("the big leak is first", ranked.get(0) == leak);
        check("the resolved report is last, even with a high score", ranked.get(2) == done);
        check("the original list keeps its order", all.get(0) == small);
        check("urgency label HIGH for 40", calculator.urgencyLabel(40).equals("HIGH"));
        check("urgency label LOW for 8.5", calculator.urgencyLabel(8.5).equals("LOW"));
        check("pending = 2 and resolved = 1",
              stats.pendingCount(all) == 2 && stats.resolvedCount(all) == 1);
        check("count by location has 3 places", stats.countByLocation(all).size() == 3);
        check("count by status: 1 RESOLVED", stats.countByStatus(all).get(Status.RESOLVED) == 1);
        check("count by type: 1 LEAKAGE", stats.countByType(all).get(ProblemType.LEAKAGE) == 1);
        System.out.println(failures == 0 ? "ALL PRIORITY CHECKS PASSED" : failures + " CHECK(S) FAILED");
    }
}

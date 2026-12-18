import database.Database;
import model.ProblemReport;
import model.ProblemType;
import model.RepairWorker;
import model.Resident;
import model.Status;
import model.User;
import service.AppContext;
import service.DuplicateReportException;
import service.ReportService;
import service.StatisticsService;
import service.WorkerAssigner;
import java.io.File;
import java.util.List;
// Runs the whole system without any window and prints PASS or FAIL for every step.
public class FullFlowTest {
    private static int failures = 0;
    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) {
            failures++;
        }
    }
    private static boolean throwsIllegal(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException | IllegalStateException e) {
            return true;
        }
    }
    public static void main(String[] args) {
        System.out.println("=== 1. Users and login ===");
        AppContext ctx = AppContext.createInMemory();
        User resident = ctx.getUserManager().login("R001", "1234");
        check("resident logs in with the right password", resident instanceof Resident);
        check("wrong password is refused", ctx.getUserManager().login("R001", "wrong") == null);
        check("password is stored as a hash, not as text", !resident.getPassword().equals("1234"));
        Resident newcomer = ctx.registerResident("Sara Bekele", "0911555555", "abcd", "Kazanchis");
        check("a new resident gets the next ID (R002)", newcomer.getId().equals("R002"));
        check("a short password is refused",
                throwsIllegal(() -> ctx.registerResident("X Y", "0911", "12", "Bole")));
        RepairWorker added = ctx.registerWorker("Tadesse", "0911666666", "work", "plumber");
        check("a new worker is known to the assigner",
                ctx.getWorkerAssigner().findWorker(added.getId()) != null);
        System.out.println("=== 2. Reports and duplicates ===");
        ReportService reports = ctx.getReportService();
        check("sample data has 3 reports", reports.getAllReports().size() == 3);
        check("severity 7 is refused",
                throwsIllegal(() -> reports.submitReport("R001", "Arada", ProblemType.LEAKAGE, 7, 3)));
        ProblemReport fresh = reports.submitReport("R002", "Arada", ProblemType.NO_WATER, 3, 10);
        check("a valid report starts as SUBMITTED", fresh.getStatus() == Status.SUBMITTED);
        boolean caught = false;
        try {
            reports.submitReport("R002", " arada ", ProblemType.NO_WATER, 3, 10);
        } catch (DuplicateReportException e) {
            caught = e.getExisting().getReportId() == fresh.getReportId();
        }
        check("same place and type is found as a duplicate", caught);
        ProblemReport forced = reports.submitReport("R002", "Arada", ProblemType.NO_WATER, 3, 10, true);
        check("a duplicate can be submitted when the resident insists", forced != null);
        System.out.println("=== 3. Priority ===");
        List<ProblemReport> ranked = ctx.getPriorityCalculator().getPrioritized(reports.getAllReports());
        check("the big leak in Piassa is first", ranked.get(0).getLocation().equals("Piassa"));
        check("the original list keeps its submission order",
                reports.getAllReports().get(0).getReportId() == 1);
        System.out.println("=== 4. Worker assignment and repair ===");
        WorkerAssigner assigner = ctx.getWorkerAssigner();
        ProblemReport leak = ranked.get(0);
        List<RepairWorker> options = assigner.suggestWorkers(leak);
        check("only plumbers are suggested for a leak",
                !options.isEmpty() && options.get(0).getTrade().equals("plumber"));
        RepairWorker kebede = assigner.findWorker("W001");
        check("assigning works", assigner.assign(leak, kebede) && leak.getStatus() == Status.ASSIGNED);
        check("the worker is now busy", !kebede.isAvailable());
        ProblemReport other = reports.findById(3);
        check("a busy worker cannot get a second job", !assigner.assign(other, kebede));
        check("a repair cannot be resolved before it starts",
                throwsIllegal(() -> assigner.completeRepair(leak, kebede)));
        assigner.startRepair(leak);
        check("start moves the report to IN_PROGRESS", leak.getStatus() == Status.IN_PROGRESS);
        assigner.addNote(leak, "Pipe replaced, testing pressure");
        assigner.completeRepair(leak, kebede);
        check("resolving works and frees the worker",
                leak.getStatus() == Status.RESOLVED && kebede.isAvailable());
        check("the status cannot go backwards",
                throwsIllegal(() -> leak.updateStatus(Status.SUBMITTED)));
        check("maintenance notes were kept (3 records)", leak.getAssignment().getRecords().size() == 3);
        check("jobs of a worker are found",
                assigner.getJobsFor("W001", reports.getAllReports()).size() == 1);
        System.out.println("=== 5. Statistics ===");
        List<ProblemReport> all = reports.getAllReports();
        StatisticsService stats = ctx.getStatisticsService();
        check("pending + resolved = total",
                stats.pendingCount(all) + stats.resolvedCount(all) == all.size());
        check("Arada has the most reports (2)",
                stats.countByLocation(all).entrySet().iterator().next().getValue() == 2);
        System.out.println("=== 6. Saving to the database (SQLite) ===");
        File file = new File("test-flow.db");
        file.delete();
        Database db = new Database("jdbc:sqlite:test-flow.db");
        if (!db.isAvailable()) {
            System.out.println("SKIP  SQLite library not added to the project (see the setup guide)");
        } else {
            AppContext saved = new AppContext(db);
            for (User u : ctx.getUserManager().getAllUsers()) {
                saved.addUserEverywhere(u);
            }
            for (ProblemReport r : ctx.getReportService().getAllReports()) {
                saved.getReportService().addReport(r);
            }
            saved.save();
            AppContext loaded = AppContext.createWith(new Database("jdbc:sqlite:test-flow.db"));
            int usersBefore = ctx.getUserManager().getAllUsers().size();
            check("all users are loaded", loaded.getUserManager().getAllUsers().size() == usersBefore);
            check("all reports are loaded",
                    loaded.getReportService().getAllReports().size() == all.size());
            check("the login still works after loading",
                    loaded.getUserManager().login("R001", "1234") != null);
            ProblemReport back = loaded.getReportService().findById(leak.getReportId());
            check("status, assignment and notes survive a restart",
                    back.getStatus() == Status.RESOLVED && back.getAssignment() != null
                            && back.getAssignment().getRecords().size() == 3);
            ProblemReport next = loaded.getReportService()
                    .submitReport("R001", "Kality", ProblemType.LEAKAGE, 2, 2);
            check("a new report gets a fresh ID after loading", next.getReportId() == all.size() + 1);
            check("workers are known to the assigner after loading",
                    loaded.getWorkerAssigner().findWorker("W001") != null);
        }
        file.delete();
        System.out.println();
        System.out.println(failures == 0 ? "ALL TESTS PASSED" : failures + " TEST(S) FAILED");
        System.exit(failures == 0 ? 0 : 1);
    }
}

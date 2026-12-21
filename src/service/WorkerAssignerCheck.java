package service;
import model.ProblemReport;
import model.ProblemType;
import model.RepairWorker;
import model.Status;
public class WorkerAssignerCheck {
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
        } catch (IllegalStateException | IllegalArgumentException e) {
            return true;
        }
    }
    public static void main(String[] args) {
        WorkerAssigner assigner = new WorkerAssigner();
        RepairWorker plumber = new RepairWorker("W001", "Kebede", "0911", "work", "plumber");
        RepairWorker technician = new RepairWorker("W002", "Almaz", "0911", "work", "technician");
        assigner.addWorker(plumber);
        assigner.addWorker(technician);
        ProblemReport leak = new ProblemReport(1, "R001", "Piassa", ProblemType.LEAKAGE, 5, 50);
        ProblemReport noWater = new ProblemReport(2, "R001", "Bole", ProblemType.NO_WATER, 4, 20);
        check("a leak gets only the plumber suggested",
              assigner.suggestWorkers(leak).size() == 1
              && assigner.suggestWorkers(leak).get(0) == plumber);
        check("no water gets the technician", assigner.suggestWorkers(noWater).get(0) == technician);
        check("a worker is found by ID", assigner.findWorker("W002") == technician);
        check("assign works", assigner.assign(leak, plumber) && leak.getStatus() == Status.ASSIGNED);
        check("the plumber is now busy", !plumber.isAvailable());
        check("no free plumber is suggested now", assigner.suggestWorkers(leak).isEmpty());
        check("a busy worker cannot be assigned again", !assigner.assign(noWater, plumber));
        check("resolving before starting is refused",
              refused(() -> assigner.completeRepair(leak, plumber)));
        assigner.startRepair(leak);
        check("start repair moves to IN_PROGRESS", leak.getStatus() == Status.IN_PROGRESS);
        assigner.addNote(leak, "Replaced 2 m of pipe");
        check("an empty note is refused", refused(() -> assigner.addNote(leak, "  ")));
        assigner.completeRepair(leak);
        check("resolving works and the plumber is free again",
              leak.getStatus() == Status.RESOLVED && plumber.isAvailable());
        check("the repair history has 3 records (started, note, completed)",
              leak.getAssignment().getRecords().size() == 3);
        check("the jobs of a worker are found",
              assigner.getJobsFor("W001", java.util.List.of(leak, noWater)).size() == 1);
        System.out.println(failures == 0 ? "ALL WORKER CHECKS PASSED" : failures + " CHECK(S) FAILED");
    }
}

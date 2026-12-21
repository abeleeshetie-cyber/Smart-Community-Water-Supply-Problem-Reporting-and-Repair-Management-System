package service;
import model.MaintenanceRecord;
import model.ProblemReport;
import model.ProblemType;
import model.RepairAssignment;
import model.RepairWorker;
import model.Status;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class WorkerAssigner {
    public static final String[] TRADES = {"plumber", "technician"};
    private final List<RepairWorker> workers = new ArrayList<>();
    // HashMap by trade: all matching workers are found directly, not by scanning everyone
    private final Map<String, List<RepairWorker>> byTrade = new HashMap<>();
    // HashMap by id: finds one worker in one step
    private final Map<String, RepairWorker> byId = new HashMap<>();
    public void addWorker(RepairWorker worker) {
        if (byId.containsKey(worker.getId())) {
            return;
        }
        workers.add(worker);
        byId.put(worker.getId(), worker);
        byTrade.computeIfAbsent(worker.getTrade().toLowerCase(), k -> new ArrayList<>()).add(worker);
    }
    public List<RepairWorker> getWorkers() {
        return new ArrayList<>(workers);
    }
    public RepairWorker findWorker(String id) {
        return byId.get(id);
    }
    public String tradeFor(ProblemType type) {
        switch (type) {
            case LEAKAGE:
                return "plumber";
            default:
                return "technician";
        }
    }
    // workers with the right trade who are free
    public List<RepairWorker> suggestWorkers(ProblemReport report) {
        List<RepairWorker> result = new ArrayList<>();
        List<RepairWorker> sameTrade = byTrade.get(tradeFor(report.getType()));
        if (sameTrade != null) {
            for (RepairWorker w : sameTrade) {
                if (w.isAvailable()) {
                    result.add(w);
                }
            }
        }
        return result;
    }
    // SUBMITTED -> ASSIGNED. Returns false if the report or the worker is not ready.
    public boolean assign(ProblemReport report, RepairWorker worker) {
        if (report == null || worker == null) {
            return false;
        }
        if (report.getStatus() != Status.SUBMITTED || !worker.isAvailable()) {
            return false;
        }
        worker.setAvailable(false);
        report.setAssignment(new RepairAssignment(worker.getId()));
        report.updateStatus(Status.ASSIGNED);
        return true;
    }
    // ASSIGNED -> IN_PROGRESS
    public void startRepair(ProblemReport report) {
        if (report.getStatus() != Status.ASSIGNED) {
            throw new IllegalStateException("A repair can only start when the report is ASSIGNED");
        }
        report.updateStatus(Status.IN_PROGRESS);
        report.getAssignment().addRecord(new MaintenanceRecord("Repair started"));
    }
    public void addNote(ProblemReport report, String note) {
        if (report.getAssignment() == null) {
            throw new IllegalStateException("No worker is assigned to this report yet");
        }
        if (note == null || note.trim().isEmpty()) {
            throw new IllegalArgumentException("The note is empty");
        }
        report.getAssignment().addRecord(new MaintenanceRecord(note.trim()));
    }
    // IN_PROGRESS -> RESOLVED, and the worker is free again
    public void completeRepair(ProblemReport report, RepairWorker worker) {
        if (worker == null) {
            throw new IllegalStateException("The worker of this report is unknown");
        }
        if (report.getStatus() != Status.IN_PROGRESS) {
            throw new IllegalStateException("Only a repair that is IN_PROGRESS can be resolved");
        }
        report.getAssignment().addRecord(new MaintenanceRecord("Repair completed"));
        report.updateStatus(Status.RESOLVED);
        worker.setAvailable(true);
    }
    public void completeRepair(ProblemReport report) {
        RepairWorker worker = byId.get(report.getAssignment().getWorkerId());
        completeRepair(report, worker);
    }

    public List<ProblemReport> getJobsFor(String workerId, List<ProblemReport> reports) {
        List<ProblemReport> jobs = new ArrayList<>();
        for (ProblemReport r : reports) {
            if (r.getAssignment() != null && r.getAssignment().getWorkerId().equals(workerId)) {
                jobs.add(r);
            }
        }
        return jobs;
    }
}

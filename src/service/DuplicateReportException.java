package service;
import model.ProblemReport;
// Thrown when a very similar open report already exists.
public class DuplicateReportException extends RuntimeException {
    private final transient ProblemReport existing;
    public DuplicateReportException(ProblemReport existing) {
        super("A similar report already exists: #" + existing.getReportId());
        this.existing = existing;
    }
    public ProblemReport getExisting() {
        return existing;
    }
}

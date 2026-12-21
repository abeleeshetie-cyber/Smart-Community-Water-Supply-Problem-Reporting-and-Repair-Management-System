package service;
import model.ProblemReport;
import java.util.ArrayList;
import java.util.List;
public class PriorityCalculator {
    // The weights are named constants, so they are easy to find and change.
    public static final double SEVERITY_WEIGHT = 3;
    public static final double HOUSEHOLD_WEIGHT = 0.5;
    public static final double DAY_WEIGHT = 2;
    // score = (severity x 3) + (households x 0.5) + (days open x 2)
    public double calculate(ProblemReport report) {
        return report.getSeverity() * SEVERITY_WEIGHT
             + report.getAffectedHouseholds() * HOUSEHOLD_WEIGHT
             + report.getDaysOpen() * DAY_WEIGHT;
    }
    // Returns a sorted COPY: open reports first, most urgent first.
    // The original list keeps its submission order.
    public List<ProblemReport> getPrioritized(List<ProblemReport> reports) {
        List<ProblemReport> sorted = new ArrayList<>(reports);
        for (ProblemReport r : sorted) {
            r.setPriorityScore(calculate(r));       // recalculated every time
        }
        sorted.sort((a, b) -> {
            if (a.isOpen() != b.isOpen()) {
                return a.isOpen() ? -1 : 1;           // resolved reports go last
            }
            return Double.compare(b.getPriorityScore(), a.getPriorityScore());
        });
        return sorted;
    }
    public String urgencyLabel(double score) {
        if (score >= 30) {
            return "HIGH";
        }
        if (score >= 15) {
            return "MEDIUM";
        }
        return "LOW";
    }
}

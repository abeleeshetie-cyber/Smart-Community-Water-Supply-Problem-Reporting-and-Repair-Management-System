package service;
import model.ProblemReport;
import model.ProblemType;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
// A report is a possible duplicate when an OPEN report has the same location and
// type and was submitted in the last WINDOW_HOURS hours.
public class DuplicateDetector {
    public static final long WINDOW_HOURS = 72;
    private static String key(String location, ProblemType type) {
        return location.trim().toLowerCase() + "|" + type;
    }
    // HashMap: key = location + type, value = open reports with that key.
    // Grouping first means we do not compare every report with every other one.
    public Map<String, List<ProblemReport>> groupByLocationAndType(List<ProblemReport> reports) {
        Map<String, List<ProblemReport>> groups = new HashMap<>();
        for (ProblemReport r : reports) {
            if (r.isOpen()) {
                groups.computeIfAbsent(key(r.getLocation(), r.getType()),
                        k -> new ArrayList<>()).add(r);
            }
        }
        return groups;
    }
    // returns a similar recent open report, or null
    public ProblemReport findDuplicate(String location, ProblemType type,
                                       List<ProblemReport> existing) {
        List<ProblemReport> group = groupByLocationAndType(existing).get(key(location, type));
        if (group == null) {
            return null;
        }
        LocalDateTime limit = LocalDateTime.now().minusHours(WINDOW_HOURS);
        for (ProblemReport r : group) {
            if (r.getReportedAt().isAfter(limit)) {
                return r;
            }
        }
        return null;
    }
    // is newReport a duplicate of another report in the list?
    public boolean isDuplicate(ProblemReport newReport, List<ProblemReport> existing) {
        List<ProblemReport> others = new ArrayList<>();
        for (ProblemReport r : existing) {
            if (r.getReportId() != newReport.getReportId()) {
                others.add(r);
            }
        }
        return findDuplicate(newReport.getLocation(), newReport.getType(), others) != null;
    }
}
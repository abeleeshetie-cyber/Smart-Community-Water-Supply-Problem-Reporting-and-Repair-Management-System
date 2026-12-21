package service;
import model.ProblemReport;
import model.ProblemType;
import model.Status;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
public class StatisticsService {
    // HashMap: key = location, value = number of reports. Counting by key is its job.
    // The result is sorted so the most affected location comes first.
    public Map<String, Integer> countByLocation(List<ProblemReport> reports) {
        Map<String, Integer> counts = new HashMap<>();
        for (ProblemReport r : reports) {
            counts.merge(r.getLocation(), 1, Integer::sum);
        }
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(counts.entrySet());
        entries.sort((a, b) -> b.getValue() - a.getValue());
        Map<String, Integer> sorted = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : entries) {
            sorted.put(e.getKey(), e.getValue());
        }
        return sorted;
    }
    public Map<Status, Integer> countByStatus(List<ProblemReport> reports) {
 Map<Status, Integer> counts = new EnumMap<>(Status.class);
        for (Status s : Status.values()) {
            counts.put(s, 0);
        }
        for (ProblemReport r : reports) {
            counts.merge(r.getStatus(), 1, Integer::sum);
        }
        return counts;
    }
    public Map<ProblemType, Integer> countByType(List<ProblemReport> reports) {
        Map<ProblemType, Integer> counts = new EnumMap<>(ProblemType.class);
        for (ProblemType t : ProblemType.values()) {
            counts.put(t, 0);
        }
        for (ProblemReport r : reports) {
            counts.merge(r.getType(), 1, Integer::sum);
        }
        return counts;
    }
    public int pendingCount(List<ProblemReport> reports) {
        int n = 0;
        for (ProblemReport r : reports) {
            if (r.isOpen()) {
                n++;
            }
        }
        return n;
    }
    public int resolvedCount(List<ProblemReport> reports) {
        return reports.size() - pendingCount(reports);
    }
}

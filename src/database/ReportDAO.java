package database;
import model.MaintenanceRecord;
import model.ProblemReport;
import model.ProblemType;
import model.RepairAssignment;
import model.Status;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
// A report owns its assignment and records, but they live in three tables.
// Saving all three belongs together, so Database calls this inside ONE transaction.
public class ReportDAO {
    public void saveAll(Connection c, List<ProblemReport> reports) throws SQLException {
        try (Statement st = c.createStatement()) {
            st.executeUpdate("DELETE FROM records");
            st.executeUpdate("DELETE FROM assignments");
            st.executeUpdate("DELETE FROM reports");
        }
 String insertReport = "INSERT INTO reports (id, resident_id, location, type, severity, "
            + "households, reported_at, status, priority) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String insertAssignment =
            "INSERT INTO assignments (report_id, worker_id, assigned_at) VALUES (?, ?, ?)";
        String insertRecord = "INSERT INTO records (report_id, note, date) VALUES (?, ?, ?)";
        try (PreparedStatement psR = c.prepareStatement(insertReport);
             PreparedStatement psA = c.prepareStatement(insertAssignment);
             PreparedStatement psM = c.prepareStatement(insertRecord)) {
            for (ProblemReport r : reports) {
                psR.setInt(1, r.getReportId());
                psR.setString(2, r.getResidentId());
                psR.setString(3, r.getLocation());
                psR.setString(4, r.getType().name());          // enums are saved as text
                psR.setInt(5, r.getSeverity());
                psR.setInt(6, r.getAffectedHouseholds());
                psR.setString(7, r.getReportedAt().toString());
                psR.setString(8, r.getStatus().name());
                psR.setDouble(9, r.getPriorityScore());
                psR.executeUpdate();
                RepairAssignment a = r.getAssignment();
                if (a != null) {
                    psA.setInt(1, r.getReportId());
                    psA.setString(2, a.getWorkerId());
                    psA.setString(3, a.getAssignedAt().toString());
                    psA.executeUpdate();
                    for (MaintenanceRecord m : a.getRecords()) {
                        psM.setInt(1, r.getReportId());
                        psM.setString(2, m.getNote());
                        psM.setString(3, m.getDate().toString());
                        psM.executeUpdate();
                    }
                }
            }
        }
    }
    public List<ProblemReport> loadAll(Connection c) throws SQLException {
        List<ProblemReport> reports = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM reports ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ProblemReport r = new ProblemReport(rs.getInt("id"), rs.getString("resident_id"),
                        rs.getString("location"), ProblemType.valueOf(rs.getString("type")),
                        rs.getInt("severity"), rs.getInt("households"),
                        LocalDateTime.parse(rs.getString("reported_at")),
                        Status.valueOf(rs.getString("status")), rs.getDouble("priority"));
                loadAssignment(c, r);
                reports.add(r);
            }
        }
        return reports;
    }
    private void loadAssignment(Connection c, ProblemReport report) throws SQLException {
        String sqlA = "SELECT worker_id, assigned_at FROM assignments WHERE report_id = ?";
        try (PreparedStatement ps = c.prepareStatement(sqlA)) {
            ps.setInt(1, report.getReportId());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return;                                     // no assignment yet
                }
                report.setAssignment(new RepairAssignment(rs.getString("worker_id"),
                        LocalDateTime.parse(rs.getString("assigned_at"))));
            }
        }
        String sqlM = "SELECT note, date FROM records WHERE report_id = ? ORDER BY rowid";
        try (PreparedStatement ps = c.prepareStatement(sqlM)) {
            ps.setInt(1, report.getReportId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    report.getAssignment().addRecord(new MaintenanceRecord(
                            rs.getString("note"), LocalDateTime.parse(rs.getString("date"))));
                }
            }
        }
    }
}

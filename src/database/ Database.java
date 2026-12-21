package database;
import model.ProblemReport;
import model.RepairWorker;
import model.User;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
// The only class the rest of the program talks to. If the SQLite library is missing,
// the program still runs, but without saving.
public class Database {
    private final String url;
    private boolean available = false;
    private final UserDAO userDAO = new UserDAO();
    private final WorkerDAO workerDAO = new WorkerDAO();
    private final ReportDAO reportDAO = new ReportDAO();
    public Database() {
        this(DatabaseConnection.DEFAULT_URL);
    }
    public Database(String url) {
        this.url = url;
        try (Connection c = DatabaseConnection.getConnection(url)) {
            createTables(c);
            available = true;
        } catch (SQLException e) {
            System.out.println("Database not available (" + e.getMessage() + ").");
            System.out.println("The program runs without saving.");
            System.out.println("Add the library org.xerial:sqlite-jdbc:3.36.0.3 (see the guide).");
        }
    }
    public boolean isAvailable() {
        return available;
    }
    private void createTables(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                + "id TEXT PRIMARY KEY, name TEXT NOT NULL, phone TEXT, password TEXT NOT NULL, "
                + "role TEXT NOT NULL, trade TEXT, available INTEGER, address TEXT)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS reports ("
                + "id INTEGER PRIMARY KEY, resident_id TEXT NOT NULL, location TEXT NOT NULL, "
                + "type TEXT NOT NULL, severity INTEGER NOT NULL, households INTEGER NOT NULL, "
                + "reported_at TEXT NOT NULL, status TEXT NOT NULL, priority REAL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS assignments ("
                + "report_id INTEGER PRIMARY KEY, worker_id TEXT NOT NULL, assigned_at TEXT NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS records ("
                + "report_id INTEGER NOT NULL, note TEXT NOT NULL, date TEXT NOT NULL)");
        }
    }
    // Saves everything in ONE transaction: all of it is saved, or none of it.
    public synchronized void saveAll(List<User> users, List<ProblemReport> reports) {
        if (!available) {
            return;
        }
        try (Connection c = DatabaseConnection.getConnection(url)) {
            c.setAutoCommit(false);
            try {
                try (Statement st = c.createStatement()) {
                    st.executeUpdate("DELETE FROM users");
                }
                userDAO.saveAll(c, users);
                workerDAO.saveAll(c, users);
                reportDAO.saveAll(c, reports);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Saving failed: " + e.getMessage());
        }
    }
    public List<User> loadUsers() {
 List<User> users = new ArrayList<>();
        if (!available) {
            return users;
        }
        try (Connection c = DatabaseConnection.getConnection(url)) {
            users.addAll(userDAO.loadAll(c));
            for (RepairWorker w : workerDAO.loadAll(c)) {
                users.add(w);
            }
        } catch (SQLException e) {
            System.out.println("Loading users failed: " + e.getMessage());
        }
        return users;
    }
    public List<ProblemReport> loadReports() {
        if (!available) {
            return new ArrayList<>();
        }
        try (Connection c = DatabaseConnection.getConnection(url)) {
            return reportDAO.loadAll(c);
        } catch (SQLException e) {
            System.out.println("Loading reports failed: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}

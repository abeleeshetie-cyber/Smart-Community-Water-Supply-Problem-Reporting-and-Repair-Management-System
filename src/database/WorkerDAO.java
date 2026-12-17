package database;
import model.RepairWorker;
import model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class WorkerDAO {
    public void saveAll(Connection c, List<User> users) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(UserDAO.INSERT)) {
            for (User u : users) {
                if (u instanceof RepairWorker) {
                    RepairWorker w = (RepairWorker) u;
                    ps.setString(1, w.getId());
                    ps.setString(2, w.getName());
                    ps.setString(3, w.getPhoneNumber());
                    ps.setString(4, w.getPassword());          // already hashed
                    ps.setString(5, w.getRole());
                    ps.setString(6, w.getTrade());
                    ps.setInt(7, w.isAvailable() ? 1 : 0);
                    ps.setNull(8, Types.VARCHAR);
                    ps.executeUpdate();
                }
            }
        }
    }
    public List<RepairWorker> loadAll(Connection c) throws SQLException {
        List<RepairWorker> workers = new ArrayList<>();
        String sql = "SELECT id, name, phone, password, trade, available FROM users "
                   + "WHERE role = 'WORKER' ORDER BY id";
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RepairWorker w = new RepairWorker(rs.getString("id"), rs.getString("name"),
                        rs.getString("phone"), "temp", rs.getString("trade"),
                        rs.getInt("available") == 1);
                w.restorePasswordHash(rs.getString("password"));
                workers.add(w);
            }
        }
        return workers;
    }
}

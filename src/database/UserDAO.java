package database;
import model.Administrator;
import model.Resident;
import model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
// Saves and loads residents and administrators (workers are handled by WorkerDAO).
public class UserDAO {
    static final String INSERT =
        "INSERT INTO users (id, name, phone, password, role, trade, available, address) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    public void saveAll(Connection c, List<User> users) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(INSERT)) {
            for (User u : users) {
                if (u instanceof Resident || u instanceof Administrator) {
                    ps.setString(1, u.getId());
                    ps.setString(2, u.getName());
                    ps.setString(3, u.getPhoneNumber());
                    ps.setString(4, u.getPassword());          // already hashed
                    ps.setString(5, u.getRole());
                    ps.setNull(6, Types.VARCHAR);
                    ps.setNull(7, Types.INTEGER);
                    ps.setString(8, u instanceof Resident ? ((Resident) u).getAddress() : null);
                    ps.executeUpdate();
                }
            }
        }
    }
    public List<User> loadAll(Connection c) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, name, phone, password, role, address FROM users "
                   + "WHERE role <> 'WORKER' ORDER BY id";
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id");
                String name = rs.getString("name");
                String phone = rs.getString("phone");
                User user;
                if ("ADMIN".equals(rs.getString("role"))) {
                    user = new Administrator(id, name, phone, "temp");
                } else {
                    user = new Resident(id, name, phone, "temp", rs.getString("address"));
                }
                user.restorePasswordHash(rs.getString("password"));
                users.add(user);
            }
        }
        return users;
    }
}

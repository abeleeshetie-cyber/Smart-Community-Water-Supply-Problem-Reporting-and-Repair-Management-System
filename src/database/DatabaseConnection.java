package database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class DatabaseConnection {
    public static final String DEFAULT_URL = "jdbc:sqlite:waterdb.db";
    public static Connection getConnection() throws SQLException {
        return getConnection(DEFAULT_URL);
    }
    public static Connection getConnection(String url) throws SQLException {
        return DriverManager.getConnection(url);
    }
}

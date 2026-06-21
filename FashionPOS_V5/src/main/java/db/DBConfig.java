package db;
import java.sql.*;
public class DBConfig {
    private static final String URL = "jdbc:sqlite:pos.db";
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}

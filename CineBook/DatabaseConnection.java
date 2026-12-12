import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Opens connections to the MySQL database using JDBC.
// CHANGE PASSWORD below to your own MySQL root password.
public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/cinebook";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";

    // DriverManager finds the MySQL driver and opens a connection.
    // The caller must close it, normally with try-with-resources.
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

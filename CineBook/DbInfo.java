import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

// Shows database information using DatabaseMetaData and ResultSetMetaData.
public class DbInfo {

    public static void show() throws SQLException {

        try (Connection con = DatabaseConnection.getConnection()) {

            // DatabaseMetaData: information about the database and the driver
            DatabaseMetaData meta = con.getMetaData();
            System.out.println("Database: " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
            System.out.println("JDBC Driver: " + meta.getDriverName() + " " + meta.getDriverVersion());

            // Statement: fixed query with no user input, so no ? placeholders are needed
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM customers")) {
                if (rs.next()) {
                    System.out.println("Customers in table: " + rs.getInt(1));
                }
            }

            // ResultSetMetaData: columns of the customers table
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM customers")) {

                ResultSetMetaData md = rs.getMetaData();
                System.out.println("Column count: " + md.getColumnCount());
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    System.out.println("  " + md.getColumnName(i) + " (" + md.getColumnTypeName(i) + ")");
                }
            }
        }
    }
}

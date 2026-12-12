import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// DAO = the only class that writes SQL for customers.
public class CustomerDao {

    // INSERT one customer
    public void save(Customer customer) throws SQLException {

        String sql = "INSERT INTO customers (customer_id, name, email, phone) VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customer.getId());
            ps.setString(2, customer.name);
            ps.setString(3, customer.email);
            ps.setString(4, customer.phone);

            ps.executeUpdate();
        }
    }

    // SELECT all customers
    public ArrayList<Customer> findAll() throws SQLException {

        ArrayList<Customer> customers = new ArrayList<>();

        String sql = "SELECT customer_id, name, email, phone FROM customers ORDER BY customer_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                customers.add(new Customer(
                    rs.getInt("customer_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone")
                ));
            }
        }
        return customers;
    }

    // UPDATE a customer's phone. Returns how many rows changed.
    public int updatePhone(int customerId, String phone) throws SQLException {

        String sql = "UPDATE customers SET phone = ? WHERE customer_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, phone);
            ps.setInt(2, customerId);
            return ps.executeUpdate();
        }
    }

    // DELETE a customer. Returns how many rows were removed.
    // Fails if the customer still has bookings (foreign key), which is a good example of SQLException.
    public int delete(int customerId) throws SQLException {

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            return ps.executeUpdate();
        }
    }
}

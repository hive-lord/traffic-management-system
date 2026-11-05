import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseCredentials {
    // Change these details to match your local MySQL installation.
    private static final String URL = "jdbc:mysql://localhost:3306/traffic_management";
    private static final String USER = "traffic_user";
    private static final String PASSWORD = "traffic_pass";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

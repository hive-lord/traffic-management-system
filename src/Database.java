import java.sql.Connection;
import java.sql.SQLException;

public class Database {
    public static Connection connect() throws SQLException {
        return DatabaseCredentials.connect();
    }
}

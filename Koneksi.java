import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {
    // Sesuaikan dengan MySQL di komputermu (default XAMPP: user root, password kosong)
    private static final String URL = "jdbc:mysql://localhost:3306/YoshiHealthCenter";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection buka() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

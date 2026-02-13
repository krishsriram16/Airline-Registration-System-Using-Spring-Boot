import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class SetupDatabase {
    public static void main(String[] args) {
        String rootUrl = "jdbc:mysql://localhost:3306/?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
        String rootUser = "root";
        String rootPassword = "2716"; // Known MySQL root password
        Connection conn = null;
        Statement stmt = null;
        
        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(rootUrl, rootUser, rootPassword);
            stmt = conn.createStatement();
            System.out.println("Connected to MySQL successfully with configured root password.");
            
            // Create database
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS anime_db");
            System.out.println("Database 'anime_db' created successfully!");
            
            // Create user
            try {
                stmt.executeUpdate("CREATE USER IF NOT EXISTS 'anime_user'@'localhost' IDENTIFIED BY 'anime_pass'");
                System.out.println("User 'anime_user' created successfully!");
            } catch (Exception e) {
                // User might already exist, try to update password
                try {
                    stmt.executeUpdate("ALTER USER 'anime_user'@'localhost' IDENTIFIED BY 'anime_pass'");
                    System.out.println("User 'anime_user' password updated!");
                } catch (Exception e2) {
                    System.out.println("Note: " + e2.getMessage());
                }
            }
            
            // Grant privileges
            stmt.executeUpdate("GRANT ALL PRIVILEGES ON anime_db.* TO 'anime_user'@'localhost'");
            stmt.executeUpdate("FLUSH PRIVILEGES");
            System.out.println("Privileges granted successfully!");
            
            conn.close();
            System.out.println("Database setup completed!");
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

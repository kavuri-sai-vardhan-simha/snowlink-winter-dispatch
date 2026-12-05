package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens JDBC connections to the MySQL server running in Docker and
 * creates the SnowLink tables on first start.
 * <p>
 * Defaults match docker-compose.yml (localhost:3308, root / snowlink_pw).
 * They can be changed with -Dsnowlink.db.url, -Dsnowlink.db.user and
 * -Dsnowlink.db.password.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public final class DatabaseConnector {

    private static final String URL = System.getProperty("snowlink.db.url",
            "jdbc:mysql://localhost:3308/snowlink?createDatabaseIfNotExist=true"
            + "&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=America/Toronto");
    private static final String USER = System.getProperty("snowlink.db.user", "root");
    private static final String PASSWORD = System.getProperty("snowlink.db.password", "snowlink_pw");

    private static final String[] SCHEMA = {
        """
        CREATE TABLE IF NOT EXISTS enterprise (
            id INT AUTO_INCREMENT PRIMARY KEY,
            name VARCHAR(100) NOT NULL UNIQUE,
            type VARCHAR(20) NOT NULL
        )""",
        """
        CREATE TABLE IF NOT EXISTS organization (
            id INT AUTO_INCREMENT PRIMARY KEY,
            enterprise_id INT NOT NULL,
            name VARCHAR(100) NOT NULL,
            FOREIGN KEY (enterprise_id) REFERENCES enterprise(id)
        )""",
        """
        CREATE TABLE IF NOT EXISTS ward (
            id INT PRIMARY KEY,
            name VARCHAR(60) NOT NULL
        )""",
        """
        CREATE TABLE IF NOT EXISTS user_account (
            id INT AUTO_INCREMENT PRIMARY KEY,
            username VARCHAR(20) NOT NULL UNIQUE,
            password_hash CHAR(64) NOT NULL,
            full_name VARCHAR(60) NOT NULL,
            email VARCHAR(100) NOT NULL UNIQUE,
            phone VARCHAR(12) NOT NULL,
            role VARCHAR(20) NOT NULL,
            organization_id INT NOT NULL,
            ward_id INT NULL,
            created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
            FOREIGN KEY (organization_id) REFERENCES organization(id),
            FOREIGN KEY (ward_id) REFERENCES ward(id)
        )""",
        """
        CREATE TABLE IF NOT EXISTS vehicle (
            id INT AUTO_INCREMENT PRIMARY KEY,
            plate VARCHAR(10) NOT NULL UNIQUE,
            vehicle_type VARCHAR(30) NOT NULL,
            status VARCHAR(20) NOT NULL,
            enterprise_id INT NOT NULL,
            FOREIGN KEY (enterprise_id) REFERENCES enterprise(id)
        )""",
        """
        CREATE TABLE IF NOT EXISTS work_request (
            id INT AUTO_INCREMENT PRIMARY KEY,
            request_type VARCHAR(20) NOT NULL,
            status VARCHAR(20) NOT NULL,
            sender_id INT NOT NULL,
            receiver_id INT NULL,
            receiver_org_id INT NOT NULL,
            parent_id INT NULL,
            ward_id INT NULL,
            address VARCHAR(150) NULL,
            issue_type VARCHAR(40) NULL,
            priority VARCHAR(10) NULL,
            vehicle_id INT NULL,
            quantity_tonnes INT NULL,
            needed_by DATE NULL,
            message VARCHAR(500) NULL,
            response_note VARCHAR(500) NULL,
            created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
            resolved_at DATETIME NULL,
            FOREIGN KEY (sender_id) REFERENCES user_account(id),
            FOREIGN KEY (receiver_id) REFERENCES user_account(id),
            FOREIGN KEY (receiver_org_id) REFERENCES organization(id),
            FOREIGN KEY (parent_id) REFERENCES work_request(id),
            FOREIGN KEY (ward_id) REFERENCES ward(id),
            FOREIGN KEY (vehicle_id) REFERENCES vehicle(id) ON DELETE SET NULL
        )"""
    };

    private DatabaseConnector() {
    }

    /**
     * @return a new connection (close it with try-with-resources)
     * @throws SQLException if MySQL cannot be reached
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Creates the tables if they do not exist and loads the starting data
     * the first time the application runs.
     *
     * @throws SQLException if MySQL cannot be reached
     */
    public static void initialize() throws SQLException {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            for (String ddl : SCHEMA) {
                st.executeUpdate(ddl);
            }
        }
        DataSeeder.seedIfEmpty();
    }
}

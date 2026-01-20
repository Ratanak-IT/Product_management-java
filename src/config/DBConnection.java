package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DBConnection {
    // Singleton pattern
    private static Connection conn;

    // need static to singleton pattern
    public static Connection getConn() {
        if (conn == null) {
            init();
        }
        return conn;
    } // យក connection ទៅប្រើនៅ class ផ្សេង

    // Initialize a connection object
    public static void init() { // initialize database connection
        if (conn == null) { // បើ connection មិនទាន់មាន → បង្កើតថ្មី
            // Start JDBC foundation steps
            // Step 1. Load driver
            try {
                Class.forName("org.postgresql.Driver"); // ប្រាប់ Java ថា៖ Hey! Load PostgreSQL JDBC Driver
            } catch (ClassNotFoundException e) { // បើ driver មិនមានវានិងលោតនូវ ClassNotFoundException
                System.out.println("driver not found" + e.getMessage());
            }

            // step2 define connection URL
            final String DB_URL = "jdbc:postgresql://localhost:1681/productdb"; // DataBase URL
            Properties properties = new Properties();
            properties.put("user", "postgres");
            properties.put("password", "0116");

            // step 3 Establish connection
            try {
                conn = DriverManager.getConnection(DB_URL, properties); // បង្កើត connection ពិតៗទៅ database
                System.out.println("Database connected successfully on port 1681!");
            } catch (Exception e) {
                System.out.println("SQL Connection error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
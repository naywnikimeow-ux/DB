package catcafe.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.InputStream;

public class atabaseConnection {
    private static Connection connection = null;
    private static String currentUrl = null;
    private static String currentUser = null;
    private static String currentPassword = null;
    
    // Настройки для PostgreSQL
    private static final String PG_DRIVER = "org.postgresql.Driver";
    private static final String PG_URL = "jdbc:postgresql://ep-falling-base-almen49a.c-3.eu-central-1.aws.neon.tech:5432/neondb?sslmode=require";
    private static final String PG_USER = "neondb_owner";
    private static final String PG_PASSWORD = "npg_BoYNbJrIwC21";
    
    // Настройки для Firebird (Ред БД)
    private static final String FB_DRIVER = "org.firebirdsql.jdbc.FBDriver";
    private static final String FB_URL = "jdbc:firebirdsql://localhost:3050/C:/Users/0l9/Desktop/CAT.FDB";
    private static final String FB_USER = "SYSDBA";
    private static final String FB_PASSWORD = "1";
    
    static {
        try {
            Class.forName(PG_DRIVER);
            Class.forName(FB_DRIVER);
        } catch (ClassNotFoundException e) {
            System.out.println("⚠️ Драйвер не найден: " + e.getMessage());
        }
    }
    
    public static void reloadConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {}
        connection = null;
        currentUrl = null;
    }

    private static void applyConfig() {
        if (DBConfig.isPostgreSQL()) {
            currentUrl = PG_URL;
            currentUser = PG_USER;
            currentPassword = PG_PASSWORD;
            System.out.println("🐘 Используется PostgreSQL (облачный)");
        } else if (DBConfig.isFirebird()) {
            currentUrl = FB_URL;
            currentUser = FB_USER;
            currentPassword = FB_PASSWORD;
            System.out.println("🔥 Используется Firebird (Ред БД)");
        } else {
            System.out.println("⚠️ БД не выбрана");
        }
    }
    
    public static Connection getConnection() throws SQLException {
        if (currentUrl == null) {
            applyConfig();
        }
        if (currentUrl == null) {
            throw new SQLException("База данных не выбрана");
        }
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(currentUrl, currentUser, currentPassword);
                System.out.println("✅ Подключено к БД");
            }
        } catch (SQLException e) {
            System.out.println("❌ Ошибка подключения: " + e.getMessage());
            throw e;
        }
        return connection;
    }
    
    public static void closeConnection() {
        if (connection != null) {
            try { connection.close(); } catch (SQLException e) {}
        }
    }
}
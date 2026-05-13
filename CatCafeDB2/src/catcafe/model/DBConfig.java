package catcafe.model;

public class DBConfig {
    private static String currentDB = null; // "postgresql" или "firebird"
    
    public static void setCurrentDB(String db) {
        currentDB = db;
        atabaseConnection.reloadConnection();
    }
    
    public static String getCurrentDB() {
        return currentDB;
    }
    public static boolean isPostgreSQL() { return "postgresql".equals(currentDB); }
    public static boolean isFirebird() { return "firebird".equals(currentDB); }
}
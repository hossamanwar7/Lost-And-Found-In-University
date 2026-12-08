         package connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String SERVER =
            System.getProperty("db.server", "localhost");

    private static final String DATABASE =
            System.getProperty("db.name", "LostAndFoundUniversity");

    private static final String URL =
            "jdbc:sqlserver://" + SERVER + ";"
                    + "databaseName=" + DATABASE + ";"
                    + "integratedSecurity=true;"
                    + "encrypt=true;"
                    + "trustServerCertificate=true;";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {

        Connection con = DriverManager.getConnection(URL);

        System.out.println("Connected Successfully!");
        System.out.println("Database: " + DATABASE);

        return con;
    }
}

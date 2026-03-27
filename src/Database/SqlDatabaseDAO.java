package Database;

import java.sql.*;
//import java.sql.Connection;
//import java.sql.DriverManager;
//mport java.sql.SQLException;
//import java.util.Properties;

import com.microsoft.sqlserver.jdbc.SQLServerDataSource;

public class SqlDatabaseDAO {

    // Not using environment variables for server/database/username/password in this example, but you can set them if needed
    // Azure SQL Database connection parameters
    //private static final String SQL_SERVER = System.getenv("SQL_SERVER"); // e.g., "your-server.database.windows.net"
    //private static final String DATABASE_NAME = System.getenv("DATABASE_NAME"); // e.g., "your-database"
    private String _userName = null; // System.getenv("USERNAME"); e.g., "your-username"
    private String _password = null; // System.getenv("PASSWORD"); e.g., "your-password"

    private String _connectionString = null;
        // "jdbc:sqlserver://" + SQL_SERVER +
        // ";database=" + DATABASE_NAME + ";encrypt=true;trustServerCertificate=true;";
    
    private Connection _connection;

    public SqlDatabaseDAO(String jdbcConnection, String jdbcUsername, String jdbcPassword) {
        this._connectionString = jdbcConnection;
        this._userName = jdbcUsername;
        this._password = jdbcPassword;
    }

    /**
     * Initialize SQL Database connection
     */
    public String InitializeConnection() {
        try {
            // Check if connection parameters are set
            if (_connectionString == null || _connectionString.isEmpty()) {
                System.err.println("SQL Database connection parameters not set.");
                _connection = null;
                return "Connection parameters not set";
            }

            // Load SQL Server JDBC driver
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

            // Set connection properties
            // Properties connectionProps = new Properties();
            // if (_userName != null && _password != null) {
            //     connectionProps.put("User", _userName);
            //     connectionProps.put("Password", _password);
            // }
            // connectionProps.put("encrypt", "true");
            // connectionProps.put("trustServerCertificate", "true");
            //connectionProps.put("Trusted_Connection", "true");
            //connectionProps.put("MultipleActiveResultSets", "true");
            //connectionProps.put("hostNameInCertificate", "*.database.windows.net");
            //connectionProps.put("loginTimeout", "30");

            //_connection = DriverManager.getConnection(_connectionString, connectionProps);

            // Create connection
            if (_userName != null && _password != null) {
                _connection = DriverManager.getConnection(_connectionString, _userName, _password);
            } else {
                _connection = DriverManager.getConnection(_connectionString);
            }
            System.err.println("Connection String (without password): " + _connectionString.replaceAll("password=[^;]*", "password=***"));
            return "Connection successful";
            
        } catch (ClassNotFoundException e) {
            System.err.println("SQL Server JDBC driver not found.");
            System.err.println("To use SQL Database, add Microsoft SQL Server JDBC driver to your project.");
            _connection = null;
            return "Driver not found";
        } catch (SQLException e) {
            System.err.println("Failed to connect to SQL Database: " + e.getMessage());
            System.err.println("Connection String (without password): " + _connectionString.replaceAll("password=[^;]*", "password=***"));
            _connection = null;
            return "Connection failed: " + e.getMessage();
        }
    }
}

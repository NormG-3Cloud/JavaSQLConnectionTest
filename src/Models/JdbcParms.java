package Models;

public class JdbcParms {
    private String jdbcConnection = null;
    private String jdbcUsername = null;
    private String jdbcPassword = null;
    
    // Default constructor
    public JdbcParms() {
    }
    
    // Parameterized constructor
    public JdbcParms(String jdbcConnection, String jdbcUsername, String jdbcPassword) {
        this.jdbcConnection = jdbcConnection;
        this.jdbcUsername = jdbcUsername;
        this.jdbcPassword = jdbcPassword;
    }
    
    // Getter methods
    public String getJdbcConnection() {
        return jdbcConnection   ;
    }

    public String getJdbcUsername() {
        return jdbcUsername;
    }

    public String getJdbcPassword() {
        return jdbcPassword;
    }
    
    // Setter methods
    public void setJdbcConnection(String jdbcConnection) {
        this.jdbcConnection = jdbcConnection;
    }

    public void setJdbcUsername(String jdbcUsername) {
        this.jdbcUsername = jdbcUsername;
    }

    public void setJdbcPassword(String jdbcPassword) {
        this.jdbcPassword = jdbcPassword;
    }
}
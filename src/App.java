import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

import Models.JdbcParms;
import Database.SqlDatabaseDAO;

public class App {

    private static SqlDatabaseDAO _sqlDatabaseDAO;

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
      
        // Create JdbcParms endpoint
        server.createContext("/jdbcparms", new JdbcParmsHandler());
         
        // Set the executor (using default)
        server.setExecutor(null);
        
        // Start the server
        server.start();
    }

    // Handler for JdbcParms POST endpoint
    static class JdbcParmsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Enable CORS
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
            
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(200, 0);
                exchange.getResponseBody().close();
                return;
            }
            
            if ("POST".equals(exchange.getRequestMethod())) {
                try {
                    // Read request body
                    String requestBody = readRequestBody(exchange);
                    
                    // Parse JSON to JdbcParms object
                    JdbcParms jdbcParms = parseJdbcParmsFromJson(requestBody);
                    
                    _sqlDatabaseDAO = new SqlDatabaseDAO(jdbcParms.getJdbcConnection(), jdbcParms.getJdbcUsername(), jdbcParms.getJdbcPassword());
                    String connectionStatus = _sqlDatabaseDAO.InitializeConnection();
                    System.out.println("Connection status: " + connectionStatus);
                    
                    // Process the JdbcParms (for now, just echo it back)
                    String jsonResponse = jdbcParmsToJson(jdbcParms, connectionStatus);

                    // Set response headers
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    
                    // Send response
                    exchange.sendResponseHeaders(200, jsonResponse.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(jsonResponse.getBytes());
                    os.close();
                    
                } catch (Exception e) {
                    // Handle parsing or processing errors
                    String errorResponse = "{\"error\": \"Failed to process JdbcParms: " + escapeJson(e.getMessage()) + "\"}";
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(400, errorResponse.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(errorResponse.getBytes());
                    os.close();
                }
            // } else if ("GET".equals(exchange.getRequestMethod())) {
            //     // GET method returns example JdbcParms structure
            //     JdbcParms exampleParms = new JdbcParms();
            //     String jsonResponse = jdbcParmsToJson(exampleParms, "Not connected");
                
            //     exchange.getResponseHeaders().set("Content-Type", "application/json");
            //     exchange.sendResponseHeaders(200, jsonResponse.getBytes().length);
            //     OutputStream os = exchange.getResponseBody();
            //     os.write(jsonResponse.getBytes());
            //     os.close();
            } else {
                exchange.sendResponseHeaders(405, 0); // Method Not Allowed
                exchange.getResponseBody().close();
            }
        }
        
        private String readRequestBody(HttpExchange exchange) throws IOException {
            StringBuilder requestBody = new StringBuilder();
            try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(exchange.getRequestBody()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    requestBody.append(line);
                }
            }
            return requestBody.toString();
        }
        
        private JdbcParms parseJdbcParmsFromJson(String json) {
            // Create JdbcParms with default values
            JdbcParms parms = new JdbcParms();
            
            // Simple JSON parsing (for production use proper JSON library like Jackson/Gson)
            String connection = extractJsonStringValue(json, "jdbcConnection");
            if (connection != null) {
                parms.setJdbcConnection(connection);
            }
            
            String username = extractJsonStringValue(json, "jdbcUsername");
            if (username != null) {
                parms.setJdbcUsername(username);
            }
            
            String password = extractJsonStringValue(json, "jdbcPassword");
            if (password != null) {
                parms.setJdbcPassword(password);
            }
            
            return parms;
        }
        
        private String extractJsonStringValue(String json, String key) {
            String searchPattern = "\"" + key + "\":";
            int startIndex = json.indexOf(searchPattern);
            if (startIndex == -1) return null;
            
            startIndex += searchPattern.length();
            
            // Skip any whitespace
            while (startIndex < json.length() && Character.isWhitespace(json.charAt(startIndex))) {
                startIndex++;
            }
            
            // Check for opening quote
            if (startIndex >= json.length() || json.charAt(startIndex) != '"') return null;
            startIndex++; // Skip the opening quote
            
            int endIndex = json.indexOf("\"", startIndex);
            if (endIndex == -1) return null;
            
            return json.substring(startIndex, endIndex);
        }
        
        private String jdbcParmsToJson(JdbcParms parms, String connectionStatus) {
            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"status\": \"received\",");
            json.append("\"jdbcConnection\": \"").append(escapeJson(parms.getJdbcConnection())).append("\",");
            json.append("\"jdbcUsername\": \"").append(escapeJson(parms.getJdbcUsername())).append("\",");
            json.append("\"jdbcPassword\": \"[HIDDEN]\",");
            json.append("\"connectionStatus\": \"").append(escapeJson(connectionStatus)).append("\"");
            json.append("}");
            return json.toString();
        }
        
        private String escapeJson(String str) {
            if (str == null) return "";
            return str.replace("\\", "\\\\")
                     .replace("\"", "\\\"")
                     .replace("\\n", "\\\\n")
                     .replace("\\r", "\\\\r")
                     .replace("\\t", "\\\\t");
        }
    }
}

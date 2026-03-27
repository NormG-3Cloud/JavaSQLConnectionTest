# JavaSQLConnectionTest
Connect to local SQL Server and also to Azure SQL databases using JDBC driver for Microsoft SQL Server
Created a project to learn how to connect to my local SQL Server and also to Azure SQL databases. I did not use maven or gradle.

To be able to connect to SQL Server (these are steps I followed from a google search):

1. Need JDBC Driver for Microsoft SQL Server (downloaded the current version at the time)
    https://learn.microsoft.com/en-us/sql/connect/jdbc/download-microsoft-jdbc-driver-for-sql-server?view=sql-server-ver17
    a. Download Microsoft JDBC Driver 13.4.0 for SQL Server (zip)
    https://go.microsoft.com/fwlink/?linkid=2356503
b. Download Microsoft JDBC Driver 13.4.0 for SQL Server (tar.gz)
    https://go.microsoft.com/fwlink/?linkid=2356504
2. Unzip the file and add the jar file to the lib directory of the project
    I created a directory under the lib directory and placed the jar file there.
    I noticed in the settings.json file that for referenceLibraries, it had a path of "lib/**/*.jar"
3. Added the following to the launch.json (path should match the lib path of the jar file)
    "classpath": [ "${workspaceFolder}/lib/mssql-jdbc-13_4_0/mssql-jdbc-13.4.0.jre11.jar" ]

The app uses an api endpoint that accepts a POST request with the following json: (Note: api uses port 8080, http://localhost:8080/jdbcparms)
{ 
    "jdbcConnection": "connection string", 
    "jdbcUsername": "user/admin", 
    "jdbcPassword": "password" 
}

Examples:
Local SQL Server database connection json
{ 
    "jdbcConnection": "jdbc:sqlserver://localhost;database=database name;encrypt=true;trustServerCertificate=true;", 
    "jdbcUsername": "sa", 
    "jdbcPassword": "password" 
}

Azure SQL Database connection json
{ 
    "jdbcConnection": "jdbc:sqlserver://azure sql server.database.windows.net;Initial Catalog=database name;Persist Security Info=False;MultipleActiveResultSets=False;Encrypt=True;TrustServerCertificate=False;Connection Timeout=30;", 
    "jdbcUsername": "user or admin name", 
    "jdbcPassword": "password" 
}

Note:
Configuration of local SQL Server is set for both Windows authentication or SQL Server authentication
Configuration of Azure SQL Server is set for both Entra Id and SQL Server logins

Ran into this problem: Trying to connect to local sql server from java application. Getting connection refused possibly because a) database doesn't exist b) database is not running c) blocked by firewall d) connection properties doesn't allow TCP/IP. Turning off the firewall did not resolve the problem. The cause of the problem was the database was not accepting TCP/IP connections. Checking the SQL Server configuration, it was disabled. Enabling it resolved the connection problem.

my launch.json in .vscode

{ 
    // Use IntelliSense to learn about possible attributes. 
    // Hover to view descriptions of existing attributes. 
    // For more information, visit: https://go.microsoft.com/fwlink/?linkid=830387 
    "version": "0.2.0", 
    "configurations": [ 
        { 
            "type": "java", 
            "name": "Current File", 
            "request": "launch", 
            "mainClass": "${file}", 
            "env": { 
                "SQL_SERVER": "your_server_name.database.windows.net", 
                "DATABASE_NAME": "your_database_name", "USERNAME": 
                "your_username", 
                "PASSWORD": "your_password" 
            } 
        } 
    ], 
    "classpath": [ "${workspaceFolder}/lib/mssql-jdbc-13_4_0/mssql-jdbc-13.4.0.jre11.jar" ] 
}

my settings.json in .vscode

{ 
    "java.project.sourcePaths": ["src"], 
    "java.project.outputPath": "bin", 
    "java.project.referencedLibraries": [ 
        "lib/**/*.jar" 
    ] 
}

## Getting Started

Welcome to the VS Code Java world. Here is a guideline to help you get started to write Java code in Visual Studio Code.

## Folder Structure

The workspace contains two folders by default, where:

- `src`: the folder to maintain sources
- `lib`: the folder to maintain dependencies

Meanwhile, the compiled output files will be generated in the `bin` folder by default.

> If you want to customize the folder structure, open `.vscode/settings.json` and update the related settings there.

## Dependency Management

The `JAVA PROJECTS` view allows you to manage your dependencies. More details can be found [here](https://github.com/microsoft/vscode-java-dependency#manage-dependencies).

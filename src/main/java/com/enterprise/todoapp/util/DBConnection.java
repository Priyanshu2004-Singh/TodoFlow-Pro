package com.enterprise.todoapp.util;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;

/**
 * Provides JDBC connections using JNDI first and DriverManager as a fallback.
 */
public final class DBConnection {

    private static final DataSource DATA_SOURCE = initializeDataSource();

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        if (DATA_SOURCE != null) {
            return DATA_SOURCE.getConnection();
        }

        String driver = AppConfig.get("jdbc.driver", "com.microsoft.sqlserver.jdbc.SQLServerDriver");
        String url = AppConfig.get("jdbc.url");
        String username = AppConfig.get("jdbc.username");
        String password = AppConfig.get("jdbc.password");

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException exception) {
            throw new SQLException("JDBC driver not found: " + driver, exception);
        }

        return DriverManager.getConnection(url, username, password);
    }

    private static DataSource initializeDataSource() {
        String jndiName = AppConfig.get("db.jndi");
        if (jndiName == null || jndiName.isBlank()) {
            return null;
        }
        try {
            Object lookup = new InitialContext().lookup(jndiName);
            if (lookup instanceof DataSource dataSource) {
                return dataSource;
            }
        } catch (NamingException ignored) {
            return null;
        }
        return null;
    }
}

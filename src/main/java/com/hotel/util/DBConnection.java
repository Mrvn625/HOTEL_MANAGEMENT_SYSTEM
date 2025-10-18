package com.hotel.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private static HikariDataSource ds;
    static {
        try {
            Properties p = new Properties();
            try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
                p.load(in);
            }
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(p.getProperty("jdbcUrl"));
            config.setUsername(p.getProperty("username"));
            config.setPassword(p.getProperty("password"));
            config.setMaximumPoolSize(Integer.parseInt(p.getProperty("maximumPoolSize","10")));
            ds = new HikariDataSource(config);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    public static Connection getConnection() throws SQLException {
        return ds.getConnection();
    }
}

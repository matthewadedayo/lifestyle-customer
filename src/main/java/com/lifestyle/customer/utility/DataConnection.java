
package com.lifestyle.customer.utility;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 *
 * @author maanifannu
 */

@Slf4j
@Component
public class DataConnection {

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUser;

    @Value("${spring.datasource.password}")
    private String dbPass;

    @Value("${spring.datasource.hikari.maximum-pool-size:10}")
    private int dbMaxPoolSize;

    @Value("${spring.datasource.hikari.minimum-idle:5}")
    private int dbMinIdleTime;

    @Value("${spring.datasource.hikari.idle-timeout:30000}")
    private long dbIdleTimeOut;

    private HikariDataSource dataSource;

    @PostConstruct
    public void init() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(dbUrl);
        config.setUsername(dbUser);
        config.setPassword(dbPass);
        config.setDriverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        config.setMaximumPoolSize(dbMaxPoolSize);
        config.setMinimumIdle(dbMinIdleTime);
        config.setIdleTimeout(dbIdleTimeOut);

        // Create HikariCP DataSource
        dataSource = new HikariDataSource(config);
    }

    public Connection getDatabaseConnection() {
        try {
            Connection conn = dataSource.getConnection();
            System.out.println("Connection established: " + conn);
            return conn;
        } catch (SQLException e) {
            log.error("SQLException in Connection: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                    System.out.println("Connection closed.");
                }
            } catch (SQLException e) {
                log.error("Error closing connection: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public void closeDataSource() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            log.info("DataSource closed.");
        }
    }
}




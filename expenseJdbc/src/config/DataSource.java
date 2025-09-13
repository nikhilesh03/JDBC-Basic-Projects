package config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class DataSource {
    private static HikariConfig config = new HikariConfig();
    private static HikariDataSource ds;
    private static Properties props = new Properties();

    static {
        try {
            props.load(new FileInputStream("src/resources/config.properties"));
            config.setJdbcUrl(props.getProperty("db.url"));
            config.setUsername(props.getProperty("db.username"));
            config.setPassword(props.getProperty("db.password"));
            config.setMaximumPoolSize(20);
            config.setMinimumIdle(5);
            config.setConnectionTimeout(10000);

            config.addDataSourceProperty("ssl", "false");
            config.addDataSourceProperty("prepareThreshold", "3");
            config.addDataSourceProperty("preparedStatementCacheQueries", "256");
            config.addDataSourceProperty("preparedStatementCacheSizeMiB", "5");
            config.addDataSourceProperty("databaseMetadataCacheFields", "65536");
            config.addDataSourceProperty("databaseMetadataCacheFieldsMiB", "5");
            ds = new HikariDataSource(config);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private DataSource(){

    }

    public static Connection getConnection() throws SQLException {
        return ds.getConnection();
    }
}

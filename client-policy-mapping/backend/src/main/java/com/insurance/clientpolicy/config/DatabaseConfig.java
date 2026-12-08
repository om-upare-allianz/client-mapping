package com.insurance.clientpolicy.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.sqlite.SQLiteDataSource;

/**
 * Wires up the SQLite file as the app's only database.
 * The data folder is created on first run so a fresh clone just works.
 */
@Configuration
public class DatabaseConfig {

    @Bean
    public DataSource dataSource(@Value("${app.db.path}") String dbPath) throws IOException {
        Path file = Paths.get(dbPath).toAbsolutePath();
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }

        SQLiteDataSource dataSource = new SQLiteDataSource();
        dataSource.setUrl("jdbc:sqlite:" + file);
        // SQLite ignores foreign keys unless this is switched on per connection
        dataSource.setEnforceForeignKeys(true);
        return dataSource;
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}

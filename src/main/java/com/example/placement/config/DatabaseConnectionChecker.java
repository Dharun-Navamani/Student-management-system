package com.example.placement.config;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import javax.sql.DataSource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class DatabaseConnectionChecker implements CommandLineRunner, ApplicationListener<ApplicationFailedEvent> {
    private final DataSource dataSource;

    public DatabaseConnectionChecker(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println("Database Connected Successfully");
            System.out.println("Connected to " + metaData.getDatabaseProductName() + " " + metaData.getDatabaseProductVersion());
        } catch (Exception ex) {
            System.err.println("Database connection failed: " + ex.getMessage());
            System.err.println("Create the database if needed: CREATE DATABASE placement_db;");
        }
    }

    @Override
    public void onApplicationEvent(ApplicationFailedEvent event) {
        Throwable cause = event.getException();
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        System.err.println("Database connection failed during startup: " + cause.getMessage());
        System.err.println("Create the database if needed: CREATE DATABASE placement_db;");
    }
}

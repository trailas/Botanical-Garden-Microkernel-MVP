package model;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseConnection {
    private static final String DB_URL = "jdbc:sqlite:" + Path.of("botanical_garden.db").toAbsolutePath();

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("""
                    PRAGMA foreign_keys = ON;
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS plant_type (
                        type_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        type_name TEXT NOT NULL UNIQUE
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS zone (
                        zone_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        zone_name TEXT NOT NULL UNIQUE,
                        description TEXT
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS plant (
                        plant_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        species TEXT NOT NULL,
                        type_id INTEGER NOT NULL,
                        is_carnivorous INTEGER NOT NULL,
                        description TEXT,
                        UNIQUE(name, species),
                        FOREIGN KEY(type_id) REFERENCES plant_type(type_id)
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS plant_image (
                        image_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        plant_id INTEGER NOT NULL,
                        image_path TEXT NOT NULL,
                        FOREIGN KEY(plant_id) REFERENCES plant(plant_id) ON DELETE CASCADE
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS plant_instance (
                        instance_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        plant_id INTEGER NOT NULL,
                        zone_id INTEGER NOT NULL,
                        age INTEGER NOT NULL,
                        height_cm REAL NOT NULL,
                        health_status TEXT NOT NULL,
                        image_path TEXT,
                        FOREIGN KEY(plant_id) REFERENCES plant(plant_id) ON DELETE CASCADE,
                        FOREIGN KEY(zone_id) REFERENCES zone(zone_id)
                    )
                    """);
        } catch (SQLException exception) {
            throw new RuntimeException("Database initialization failed", exception);
        }
    }
}

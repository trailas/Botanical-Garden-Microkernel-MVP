package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ZoneRepository {

    public List<Zone> findAll() {
        List<Zone> result = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT zone_id, zone_name, description FROM zone ORDER BY zone_name");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                result.add(new Zone(resultSet.getInt("zone_id"), resultSet.getString("zone_name"), resultSet.getString("description")));
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Could not load zones", exception);
        }
        return result;
    }

    public Zone findById(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT zone_id, zone_name, description FROM zone WHERE zone_id=?")) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? new Zone(resultSet.getInt("zone_id"), resultSet.getString("zone_name"), resultSet.getString("description")) : null;
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Could not load zone by id", exception);
        }
    }

    public Zone save(String name, String description) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT OR IGNORE INTO zone(zone_name, description) VALUES(?,?)", Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.setString(2, description);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Could not save zone", exception);
        }
        return findByName(name);
    }

    public Zone findByName(String name) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT zone_id, zone_name, description FROM zone WHERE lower(zone_name)=lower(?)")) {
            statement.setString(1, name);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? new Zone(resultSet.getInt("zone_id"), resultSet.getString("zone_name"), resultSet.getString("description")) : null;
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Could not load zone by name", exception);
        }
    }
}

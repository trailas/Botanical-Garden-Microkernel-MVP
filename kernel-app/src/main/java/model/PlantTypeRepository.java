package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PlantTypeRepository {

    public List<PlantType> findAll() {
        List<PlantType> result = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT type_id, type_name FROM plant_type ORDER BY type_name");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                result.add(new PlantType(resultSet.getInt("type_id"), resultSet.getString("type_name")));
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Could not load plant types", exception);
        }
        return result;
    }

    public PlantType findById(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT type_id, type_name FROM plant_type WHERE type_id=?")) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? new PlantType(resultSet.getInt("type_id"), resultSet.getString("type_name")) : null;
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Could not load plant type by id", exception);
        }
    }

    public PlantType save(String name) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT OR IGNORE INTO plant_type(type_name) VALUES(?)", Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Could not save plant type", exception);
        }
        return findByName(name);
    }

    public PlantType findByName(String name) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT type_id, type_name FROM plant_type WHERE lower(type_name)=lower(?)")) {
            statement.setString(1, name);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? new PlantType(resultSet.getInt("type_id"), resultSet.getString("type_name")) : null;
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Could not load plant type by name", exception);
        }
    }
}

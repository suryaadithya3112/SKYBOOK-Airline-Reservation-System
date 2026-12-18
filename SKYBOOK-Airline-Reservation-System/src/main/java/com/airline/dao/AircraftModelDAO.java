package com.airline.dao;

import com.airline.model.AircraftModel;
import com.airline.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Aircraft Models fleet management.
 */
public class AircraftModelDAO {

    public List<AircraftModel> getAllAircraftModels() throws SQLException {
        List<AircraftModel> models = new ArrayList<>();
        String sql = "SELECT id, model_name, manufacturer, default_capacity, created_at " +
                "FROM aircraft_models ORDER BY manufacturer ASC, model_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                models.add(mapResultSetToModel(rs));
            }
        }
        return models;
    }

    public AircraftModel getById(int id) throws SQLException {
        String sql = "SELECT id, model_name, manufacturer, default_capacity, created_at " +
                "FROM aircraft_models WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToModel(rs);
                }
            }
        }
        return null;
    }

    public AircraftModel getByModelName(String modelName) throws SQLException {
        if (modelName == null || modelName.isBlank()) return null;

        String sql = "SELECT id, model_name, manufacturer, default_capacity, created_at " +
                "FROM aircraft_models WHERE LOWER(model_name) = LOWER(?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, modelName.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToModel(rs);
                }
            }
        }
        return null;
    }

    public boolean createAircraftModel(AircraftModel model) throws SQLException {
        String sql = "INSERT INTO aircraft_models (model_name, manufacturer, default_capacity) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, model.getModelName().trim());
            stmt.setString(2, model.getManufacturer().trim());
            stmt.setInt(3, model.getDefaultCapacity());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        model.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean updateAircraftModel(AircraftModel model) throws SQLException {
        String sql = "UPDATE aircraft_models SET model_name = ?, manufacturer = ?, default_capacity = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, model.getModelName().trim());
            stmt.setString(2, model.getManufacturer().trim());
            stmt.setInt(3, model.getDefaultCapacity());
            stmt.setInt(4, model.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteAircraftModel(int id) throws SQLException {
        String sql = "DELETE FROM aircraft_models WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private AircraftModel mapResultSetToModel(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String modelName = rs.getString("model_name");
        String manufacturer = rs.getString("manufacturer");
        int capacity = rs.getInt("default_capacity");

        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : null;

        return new AircraftModel(id, modelName, manufacturer, capacity, createdAt);
    }
}


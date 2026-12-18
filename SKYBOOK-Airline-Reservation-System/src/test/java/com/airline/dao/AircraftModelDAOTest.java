package com.airline.dao;

import com.airline.model.AircraftModel;
import com.airline.util.DBConnection;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AircraftModelDAOTest {

    private static JdbcDataSource dataSource;
    private AircraftModelDAO aircraftModelDAO;

    @BeforeAll
    static void setupDatabase() throws SQLException {
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:aircraft_test_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        dataSource.setUser("sa");
        dataSource.setPassword("");

        DBConnection.setCustomConnectionSupplier(() -> {
            try {
                return dataSource.getConnection();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });

        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS aircraft_models (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "model_name VARCHAR(100) NOT NULL UNIQUE, " +
                    "manufacturer VARCHAR(50) NOT NULL, " +
                    "default_capacity INT NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        }
    }

    @AfterAll
    static void tearDown() {
        DBConnection.resetConnectionSupplier();
    }

    @BeforeEach
    void cleanTables() throws SQLException {
        aircraftModelDAO = new AircraftModelDAO();
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM aircraft_models");
        }
    }

    @Test
    void testCreateAndRetrieveAircraftModel() throws SQLException {
        AircraftModel model = new AircraftModel("Airbus A350", "Airbus", 325);
        boolean created = aircraftModelDAO.createAircraftModel(model);

        assertTrue(created);
        assertTrue(model.getId() > 0);

        AircraftModel fetched = aircraftModelDAO.getById(model.getId());
        assertNotNull(fetched);
        assertEquals("Airbus A350", fetched.getModelName());
        assertEquals("Airbus", fetched.getManufacturer());
        assertEquals(325, fetched.getDefaultCapacity());
    }

    @Test
    void testGetByModelName() throws SQLException {
        AircraftModel model = new AircraftModel("Boeing 787-9", "Boeing", 290);
        aircraftModelDAO.createAircraftModel(model);

        AircraftModel fetched = aircraftModelDAO.getByModelName("boeing 787-9");
        assertNotNull(fetched);
        assertEquals(model.getId(), fetched.getId());
        assertEquals("Boeing 787-9", fetched.getModelName());
    }

    @Test
    void testUpdateAircraftModel() throws SQLException {
        AircraftModel model = new AircraftModel("Airbus A320", "Airbus", 180);
        aircraftModelDAO.createAircraftModel(model);

        model.setDefaultCapacity(186);
        model.setModelName("Airbus A320neo");
        boolean updated = aircraftModelDAO.updateAircraftModel(model);

        assertTrue(updated);
        AircraftModel fetched = aircraftModelDAO.getById(model.getId());
        assertEquals("Airbus A320neo", fetched.getModelName());
        assertEquals(186, fetched.getDefaultCapacity());
    }

    @Test
    void testDeleteAircraftModel() throws SQLException {
        AircraftModel model = new AircraftModel("Airbus A380", "Airbus", 555);
        aircraftModelDAO.createAircraftModel(model);

        boolean deleted = aircraftModelDAO.deleteAircraftModel(model.getId());
        assertTrue(deleted);

        assertNull(aircraftModelDAO.getById(model.getId()));
    }

    @Test
    void testGetAllAircraftModels() throws SQLException {
        aircraftModelDAO.createAircraftModel(new AircraftModel("Airbus A321", "Airbus", 220));
        aircraftModelDAO.createAircraftModel(new AircraftModel("Boeing 777-300ER", "Boeing", 396));

        List<AircraftModel> list = aircraftModelDAO.getAllAircraftModels();
        assertEquals(2, list.size());
    }
}


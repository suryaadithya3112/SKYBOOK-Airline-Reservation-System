package com.airline.service;

import com.airline.dao.AircraftModelDAO;
import com.airline.model.AircraftModel;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer coordinating Aircraft Fleet business logic and validations.
 */
public class AircraftModelService {

    private final AircraftModelDAO aircraftModelDAO;

    public AircraftModelService() {
        this.aircraftModelDAO = new AircraftModelDAO();
    }

    public AircraftModelService(AircraftModelDAO aircraftModelDAO) {
        this.aircraftModelDAO = aircraftModelDAO;
    }

    public List<AircraftModel> getAllModels() throws SQLException {
        return aircraftModelDAO.getAllAircraftModels();
    }

    public AircraftModel getById(int id) throws SQLException {
        return aircraftModelDAO.getById(id);
    }

    public AircraftModel getByModelName(String modelName) throws SQLException {
        return aircraftModelDAO.getByModelName(modelName);
    }

    public void saveModel(AircraftModel model) throws SQLException, IllegalArgumentException {
        validateModel(model);

        if (model.getId() > 0) {
            aircraftModelDAO.updateAircraftModel(model);
        } else {
            // Check for uniqueness
            AircraftModel existing = aircraftModelDAO.getByModelName(model.getModelName());
            if (existing != null) {
                throw new IllegalArgumentException("Aircraft model '" + model.getModelName() + "' already exists!");
            }
            aircraftModelDAO.createAircraftModel(model);
        }
    }

    public boolean deleteModel(int id) throws SQLException {
        return aircraftModelDAO.deleteAircraftModel(id);
    }

    private void validateModel(AircraftModel model) {
        if (model == null) {
            throw new IllegalArgumentException("Aircraft model cannot be null.");
        }
        if (model.getModelName() == null || model.getModelName().trim().isBlank()) {
            throw new IllegalArgumentException("Model name is required (e.g. Airbus A350, Boeing 787).");
        }
        if (model.getManufacturer() == null || model.getManufacturer().trim().isBlank()) {
            throw new IllegalArgumentException("Manufacturer is required (e.g. Airbus, Boeing).");
        }
        if (model.getDefaultCapacity() <= 0) {
            throw new IllegalArgumentException("Default capacity must be greater than zero.");
        }
    }
}


package com.airline.model;

import java.time.LocalDateTime;

/**
 * AircraftModel entity representing aircraft types in the airline fleet (e.g., Airbus A350, Boeing 787).
 */
public class AircraftModel {
    private int id;
    private String modelName;
    private String manufacturer;
    private int defaultCapacity;
    private LocalDateTime createdAt;

    public AircraftModel() {
    }

    public AircraftModel(int id, String modelName, String manufacturer, int defaultCapacity, LocalDateTime createdAt) {
        this.id = id;
        this.modelName = modelName;
        this.manufacturer = manufacturer;
        this.defaultCapacity = defaultCapacity;
        this.createdAt = createdAt;
    }

    public AircraftModel(String modelName, String manufacturer, int defaultCapacity) {
        this.modelName = modelName;
        this.manufacturer = manufacturer;
        this.defaultCapacity = defaultCapacity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public int getDefaultCapacity() {
        return defaultCapacity;
    }

    public void setDefaultCapacity(int defaultCapacity) {
        this.defaultCapacity = defaultCapacity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return modelName + " (" + manufacturer + " · " + defaultCapacity + " seats)";
    }
}


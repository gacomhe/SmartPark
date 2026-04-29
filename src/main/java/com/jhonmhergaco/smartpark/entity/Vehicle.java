package com.jhonmhergaco.smartpark.entity;

import com.jhonmhergaco.smartpark.enums.VehicleType;
import jakarta.persistence.*;

@Entity
@Table(name = "vehicle")
public class Vehicle {

    @Id
    private String licensePlate;

    @Enumerated(EnumType.STRING)
    private VehicleType type;

    private String ownerName;

    public Vehicle() {}

    public Vehicle(String licensePlate, VehicleType type, String ownerName) {
        this.licensePlate = licensePlate;
        this.type = type;
        this.ownerName = ownerName;
    }

    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }

    public VehicleType getType() { return type; }
    public void setType(VehicleType type) { this.type = type; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public void setPlateNumber(String abc123) {

    }
}

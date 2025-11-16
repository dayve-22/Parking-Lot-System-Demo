package main.java.com.parkinglot.models;

import main.java.com.parkinglot.enums.ParkingSpotType;
import main.java.com.parkinglot.enums.SpotStatus;

public class ParkingSpot {
    private final String spotId;
    private final ParkingSpotType type;
    private Vehicle parkedVehicle;
    private SpotStatus status;

    public ParkingSpot(String spotId, ParkingSpotType type) {
        this.spotId = spotId;
        this.type = type;
        this.status = SpotStatus.AVAILABLE;
    }

    // Getters
    public String getSpotId() { return spotId; }
    public ParkingSpotType getType() { return type; }
    public SpotStatus getStatus() { return status; }
    public Vehicle getParkedVehicle() { return parkedVehicle; }

    /**
     * Checks if the spot is available.
     * This method is synchronized to prevent race conditions
     * where two vehicles try to check the same spot.
     */
    public synchronized boolean isAvailable() {
        return status == SpotStatus.AVAILABLE;
    }

    /**
     * Occupies the spot with a vehicle.
     * Synchronized to ensure atomic update of status and vehicle.
     *
     * @return true if occupation was successful, false otherwise.
     */
    public synchronized boolean occupy(Vehicle vehicle) {
        if (isAvailable()) {
            this.parkedVehicle = vehicle;
            this.status = SpotStatus.OCCUPIED;
            return true;
        }
        return false;
    }

    /**
     * Vacates the spot.
     * Synchronized for atomic update.
     *
     * @return true if vacation was successful, false otherwise.
     */
    public synchronized boolean vacate() {
        if (!isAvailable()) {
            this.parkedVehicle = null;
            this.status = SpotStatus.AVAILABLE;
            return true;
        }
        return false;
    }
}

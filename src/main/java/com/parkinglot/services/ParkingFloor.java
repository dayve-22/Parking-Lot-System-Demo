package main.java.com.parkinglot.services;

import main.java.com.parkinglot.enums.ParkingSpotType;
import main.java.com.parkinglot.enums.VehicleType;
import main.java.com.parkinglot.models.ParkingSpot;
import main.java.com.parkinglot.models.Vehicle;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ParkingFloor {
    private final int floorNumber;
    private final List<ParkingSpot> spots;

    // For O(1) availability checks
    private final Map<ParkingSpotType, AtomicInteger> availableSpotsCount;

    public ParkingFloor(int floorNumber, List<ParkingSpot> spots) {
        this.floorNumber = floorNumber;
        this.spots = spots;
        this.availableSpotsCount = new ConcurrentHashMap<>();

        // Initialize availability count
        for (ParkingSpotType type : ParkingSpotType.values()) {
            availableSpotsCount.put(type, new AtomicInteger(0));
        }
        for (ParkingSpot spot : spots) {
            availableSpotsCount.get(spot.getType()).incrementAndGet();
        }
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    /**
     * Tries to find and occupy a spot on this floor.
     * This is the core allocation algorithm.
     * This method is synchronized to prevent race conditions at the floor level,
     * ensuring that two vehicles don't get assigned the same spot.
     */
    public synchronized Optional<ParkingSpot> findAndOccupySpot(Vehicle vehicle) {
        ParkingSpotType requiredType = getRequiredSpotType(vehicle.getType());

        // 1. Try to find the exact spot type
        Optional<ParkingSpot> spot = findAvailableSpot(requiredType);

        // 2. If it's a CAR and COMPACT is full, try for a LARGE spot
        if (spot.isEmpty() && vehicle.getType() == VehicleType.CAR) {
            if (availableSpotsCount.get(ParkingSpotType.LARGE).get() > 0) {
                spot = findAvailableSpot(ParkingSpotType.LARGE);
            }
        }

        // If a spot was found, occupy it.
        if (spot.isPresent()) {
            spot.get().occupy(vehicle);
            availableSpotsCount.get(spot.get().getType()).decrementAndGet();
            return spot;
        }

        return Optional.empty(); // No spot found on this floor
    }

    /**
     * Helper to find the first available spot of a given type.
     * This must be called from within a synchronized block.
     */
    private Optional<ParkingSpot> findAvailableSpot(ParkingSpotType type) {
        for (ParkingSpot spot : spots) {
            if (spot.getType() == type && spot.isAvailable()) {
                return Optional.of(spot);
            }
        }
        return Optional.empty();
    }

    /**
     * Releases a spot. Synchronized to ensure consistent updates.
     */
    public synchronized void vacateSpot(ParkingSpot spot) {
        if (spot.vacate()) {
            availableSpotsCount.get(spot.getType()).incrementAndGet();
        }
    }

    /**
     * Maps a VehicleType to the *preferred* ParkingSpotType.
     */
    private ParkingSpotType getRequiredSpotType(VehicleType vehicleType) {
        switch (vehicleType) {
            case MOTORCYCLE: return ParkingSpotType.MOTORCYCLE;
            case CAR: return ParkingSpotType.COMPACT;
            case BUS: return ParkingSpotType.LARGE;
            default: throw new IllegalArgumentException("Unsupported vehicle type");
        }
    }
}
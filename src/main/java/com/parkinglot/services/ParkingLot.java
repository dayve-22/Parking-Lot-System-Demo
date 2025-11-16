package main.java.com.parkinglot.services;

import main.java.com.parkinglot.models.ParkingSpot;
import main.java.com.parkinglot.models.Ticket;
import main.java.com.parkinglot.models.Vehicle;
import main.java.com.parkinglot.strategy.FeeCalculationStrategy;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class ParkingLot {

    // Singleton instance
    private static ParkingLot instance;

    private final List<ParkingFloor> floors;
    private FeeCalculationStrategy feeStrategy;

    // Tracks all active tickets.
    // Using ConcurrentHashMap for thread-safe access without blocking the entire map.
    private final Map<String, Ticket> activeTickets;

    private ParkingLot(List<ParkingFloor> floors, FeeCalculationStrategy feeStrategy) {
        this.floors = floors;
        this.feeStrategy = feeStrategy;
        this.activeTickets = new ConcurrentHashMap<>();
    }

    /**
     * Gets the singleton instance of the parking lot.
     */
    public static synchronized ParkingLot getInstance(List<ParkingFloor> floors, FeeCalculationStrategy feeStrategy) {
        if (instance == null) {
            instance = new ParkingLot(floors, feeStrategy);
        }
        return instance;
    }

    public void setFeeStrategy(FeeCalculationStrategy feeStrategy) {
        this.feeStrategy = feeStrategy;
    }

    /**
     * Parks a vehicle in the first available spot.
     * This method iterates through floors. The concurrency
     * is handled at the ParkingFloor level.
     *
     * @return A Ticket if parked successfully, or Optional.empty() if full.
     */
    public Optional<Ticket> parkVehicle(Vehicle vehicle) {
        for (ParkingFloor floor : floors) {
            Optional<ParkingSpot> spot = floor.findAndOccupySpot(vehicle);

            if (spot.isPresent()) {
                // Spot found and occupied
                Ticket ticket = new Ticket(vehicle, spot.get());
                activeTickets.put(ticket.getTicketId(), ticket);

                System.out.println("Vehicle " + vehicle.getLicensePlate() +
                        " parked at Floor " + floor.getFloorNumber() +
                        ", Spot " + spot.get().getSpotId());
                return Optional.of(ticket);
            }
        }

        // No spot found on any floor
        System.out.println("Sorry, the parking lot is full for " + vehicle.getType());
        return Optional.empty();
    }

    /**
     * Unparks a vehicle and calculates the fee.
     *
     * @param ticketId The ID of the ticket given at entry.
     * @return The calculated fee.
     * @throws IllegalArgumentException if the ticket is not found.
     */
    public double unparkVehicle(String ticketId) {
        // Retrieve and remove the ticket atomically.
        Ticket ticket = activeTickets.remove(ticketId);

        if (ticket == null) {
            throw new IllegalArgumentException("Invalid ticket ID: " + ticketId);
        }

        LocalDateTime exitTime = LocalDateTime.now();
        double fee = feeStrategy.calculateFee(ticket, exitTime);

        ParkingSpot spot = ticket.getParkingSpot();

        // Find the correct floor to vacate the spot
        for (ParkingFloor floor : floors) {
            floor.vacateSpot(spot); // The floor's method is synchronized
        }

        System.out.println("Vehicle " + ticket.getVehicle().getLicensePlate() +
                " unparked. Fee: $" + fee);
        return fee;
    }
}

package main.java.com.parkinglot;

import main.java.com.parkinglot.enums.ParkingSpotType;
import main.java.com.parkinglot.enums.VehicleType;
import main.java.com.parkinglot.models.ParkingSpot;
import main.java.com.parkinglot.models.Ticket;
import main.java.com.parkinglot.models.Vehicle;
import main.java.com.parkinglot.services.ParkingFloor;
import main.java.com.parkinglot.services.ParkingLot;
import main.java.com.parkinglot.strategy.DefaultFeeStrategy;
import main.java.com.parkinglot.strategy.FeeCalculationStrategy;

import java.util.List;
import java.util.Optional;

public class ParkingLotDemo {

    public static void main(String[] args) throws InterruptedException {
        // 1. Setup Spots for Floor 1
        List<ParkingSpot> floor1Spots = List.of(
                new ParkingSpot("F1-M1", ParkingSpotType.MOTORCYCLE),
                new ParkingSpot("F1-C1", ParkingSpotType.COMPACT),
                new ParkingSpot("F1-C2", ParkingSpotType.COMPACT),
                new ParkingSpot("F1-L1", ParkingSpotType.LARGE)
        );

        // 2. Setup Spots for Floor 2
        List<ParkingSpot> floor2Spots = List.of(
                new ParkingSpot("F2-C1", ParkingSpotType.COMPACT),
                new ParkingSpot("F2-L1", ParkingSpotType.LARGE)
        );

        // 3. Create Floors
        ParkingFloor floor1 = new ParkingFloor(1, floor1Spots);
        ParkingFloor floor2 = new ParkingFloor(2, floor2Spots);

        // 4. Create Fee Strategy
        FeeCalculationStrategy feeStrategy = new DefaultFeeStrategy();

        // 5. Initialize the Parking Lot (Singleton)
        ParkingLot parkingLot = ParkingLot.getInstance(List.of(floor1, floor2), feeStrategy);

        System.out.println("--- Parking Vehicles ---");

        // 6. Park vehicles
        Vehicle car1 = new Vehicle("CAR-001", VehicleType.CAR);
        Optional<Ticket> ticket1 = parkingLot.parkVehicle(car1); // Should go to F1-C1

        Vehicle car2 = new Vehicle("CAR-002", VehicleType.CAR);
        Optional<Ticket> ticket2 = parkingLot.parkVehicle(car2); // Should go to F1-C2

        Vehicle bus1 = new Vehicle("BUS-001", VehicleType.BUS);
        Optional<Ticket> ticket3 = parkingLot.parkVehicle(bus1); // Should go to F1-L1

        // This car will check F1, find COMPACT full, then take LARGE (F1-L1 is taken)
        // So it will go to Floor 2, C1
        Vehicle car3 = new Vehicle("CAR-003", VehicleType.CAR);
        Optional<Ticket> ticket4 = parkingLot.parkVehicle(car3); // Should go to F2-C1

        // This car will check F1 (full), then F2, find C1 full, and take L1
        Vehicle car4 = new Vehicle("CAR-004", VehicleType.CAR);
        Optional<Ticket> ticket5 = parkingLot.parkVehicle(car4); // Should go to F2-L1

        // This car should find the lot full for COMPACT/LARGE
        Vehicle car5 = new Vehicle("CAR-005", VehicleType.CAR);
        Optional<Ticket> ticket6 = parkingLot.parkVehicle(car5); // Should be full

        if (ticket6.isEmpty()) {
            System.out.println("Parking lot is full for CAR-005, as expected.");
        }


        System.out.println("\n--- Unparking Vehicle CAR-001 ---");

        // 7. Simulate time passing for the first car
        // In a real app, you'd just let time pass. We'll just unpark immediately.
        // The fee logic will charge for at least 1 hour.

        if (ticket1.isPresent()) {
            // Wait 2 seconds to simulate parking duration (for demo)
            Thread.sleep(2000);
            double fee = parkingLot.unparkVehicle(ticket1.get().getTicketId());
            System.out.println("CAR-001 paid: $" + fee);
        }

        System.out.println("\n--- Parking another car ---");

        // 8. Now that CAR-001 (F1-C1) has left, CAR-005 should find a spot.
        ticket6 = parkingLot.parkVehicle(car5); // Should now go to F1-C1

    }
}

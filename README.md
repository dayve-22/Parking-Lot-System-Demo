# Smart Parking Lot System (Java LLD)
This project is a Java-based low-level design (LLD) for a smart parking lot management system. It provides the backend logic for managing vehicle entry, exit, parking space allocation, and fee calculation. The system is designed to be efficient, extensible, and safe for concurrent operations.

## **🚀 Features**
### Dynamic Spot Allocation: Automatically assigns the best-fitting spot (Motorcycle, Compact, Large) based on vehicle type (Motorcycle, Car, Bus).

### Flexible Fee Calculation: Uses a Strategy Pattern to calculate fees, making it easy to change pricing rules (e.g., add weekend or overnight rates) without altering the core logic.

### Ticket Management: Issues a unique Ticket on entry and uses it to process the vehicle's exit and calculate fees.

### Concurrency Safe: Designed to handle multiple vehicles entering and exiting simultaneously using synchronized methods and concurrent collections.

### Multi-Floor Support: The system can manage a parking lot with any number of floors, each with its own unique layout of parking spots.

## **🏗️ Design Overview**
This system is built using core object-oriented design principles to ensure it is robust and maintainable.

## **Key Design Patterns**
### Singleton Pattern: The ParkingLot class is implemented as a singleton to ensure that only one instance of the parking lot exists and controls the entire system.

### Strategy Pattern: The FeeCalculationStrategy interface allows for different fee-calculating algorithms to be "plugged in." The DefaultFeeStrategy is a concrete implementation of this interface.

### Facade Pattern: The ParkingLot class acts as a simple facade for the entire system. A client (like an API controller) only needs to interact with parkVehicle() and unparkVehicle() methods, hiding the complex internal logic of finding spots and managing tickets.

## **Concurrency Handling**
Concurrency is a critical requirement. This design handles it in two main ways:

### synchronized Methods: The findAndOccupySpot and vacateSpot methods in the ParkingFloor class are synchronized. This ensures that two vehicles (on two different threads) cannot try to claim the same spot or interfere with the floor's availability count at the exact same time.

### ConcurrentHashMap: The activeTickets map in the ParkingLot class is a ConcurrentHashMap. This allows for high-performance, thread-safe adding and removing of tickets without needing to lock the entire ParkingLot object.

## ***🏃 How to Run***
You can compile and run this project from any standard Java IDE or from the command line.

### Prerequisites
Java Development Kit (JDK) 11 or newer.

Command Line Instructions
Organize Files: Place all .java files into the directory structure shown above.

Compile: From the src/main/java/ directory, compile all the Java files.

Bash

# From inside the src/main/java/ directory
javac com/parkinglot/*.java com/parkinglot/enums/*.java com/parkinglot/models/*.java com/parkinglot/services/*.java com/parkinglot/strategy/*.java
Run: Go back to the root java directory (the parent of com) and run the ParkingLotDemo class.

Bash

# Go up one level
cd ../.. 

# Run the demo (using the fully qualified class name)
java com.parkinglot.ParkingLotDemo
Example Output
You will see the console output from the demo class as it parks and unparks vehicles:

--- Parking Vehicles ---
Vehicle CAR-001 parked at Floor 1, Spot F1-C1
Vehicle CAR-002 parked at Floor 1, Spot F1-C2
Vehicle BUS-001 parked at Floor 1, Spot F1-L1
Vehicle CAR-003 parked at Floor 2, Spot F2-C1
Vehicle CAR-004 parked at Floor 2, Spot F2-L1
Sorry, the parking lot is full for CAR
Parking lot is full for CAR-005, as expected.

--- Unparking Vehicle CAR-001 ---
Vehicle CAR-001 unparked. Fee: $10.0
CAR-001 paid: $10.0

--- Parking another car ---
Vehicle CAR-005 parked at Floor 1, Spot F1-C1

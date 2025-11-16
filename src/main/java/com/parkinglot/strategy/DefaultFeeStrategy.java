package main.java.com.parkinglot.strategy;

import main.java.com.parkinglot.enums.VehicleType;
import main.java.com.parkinglot.models.Ticket;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

public class DefaultFeeStrategy implements FeeCalculationStrategy {

    // Simple hourly rates
    private static final Map<VehicleType, Double> HOURLY_RATES = Map.of(
            VehicleType.MOTORCYCLE, 5.0,
            VehicleType.CAR, 10.0,
            VehicleType.BUS, 20.0
    );

    @Override
    public double calculateFee(Ticket ticket, LocalDateTime exitTime) {
        Duration duration = Duration.between(ticket.getEntryTime(), exitTime);

        // Calculate hours parked, rounding up.
        // 1 minute counts as 1 hour. 61 minutes counts as 2 hours.
        long hours = (long) Math.ceil(duration.toMinutes() / 60.0);

        // Ensure at least 1 hour is charged
        if (hours == 0) {
            hours = 1;
        }

        double rate = HOURLY_RATES.get(ticket.getVehicle().getType());
        return hours * rate;
    }
}

/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.coursework;

import java.util.Objects;

import uk.ac.keele.csc30067.airport.Flight;

// TODO: replace xxxxxxxx in the @author tag with your 8-digit Student ID
/**
 * A flight that reports half its actual remaining fuel, rounded down.
 * All other operations retain the behavior of the original flight.
 * Applying emergency handling again does not halve the fuel a second time.
 *
 * @author xxxxxxxx
 */
public final class EmergencyFlight implements Flight {
    private final Flight flight;

    /**
     * Gives emergency handling to any flight, including an emergency flight.
     *
     * @param flight the flight to handle
     * @throws NullPointerException if the flight is null
     */
    public EmergencyFlight(Flight flight) {
        Objects.requireNonNull(flight, "flight");
        this.flight = flight instanceof EmergencyFlight emergency ? emergency.flight : flight;
    }

    @Override
    public String getCallsign() {
        return flight.getCallsign();
    }

    @Override
    public int getScheduledTime() {
        return flight.getScheduledTime();
    }

    /**
     * Returns half the current actual fuel, rounded towards negative infinity.
     *
     * @return half the current actual fuel in whole minutes
     */
    @Override
    public int getFuelRemaining() {
        return Math.floorDiv(flight.getFuelRemaining(), 2);
    }

    @Override
    public int getPassengers() {
        return flight.getPassengers();
    }

    @Override
    public int getGate() {
        return flight.getGate();
    }

    /**
     * Applies exactly one tick to the original flight.
     */
    @Override
    public void tick() {
        flight.tick();
    }
}

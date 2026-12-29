package uk.ac.keele.csc30067.coursework;

import java.util.Objects;

import uk.ac.keele.csc30067.airport.ConcurrentAirport;
import uk.ac.keele.csc30067.airport.Flight;

/**
 * Sends off departures until the departure queue is closed and empty.
 *
 * @author 24038129
 */
public final class DepartureHandler extends Thread {
    private final ConcurrentAirport airport;
    private final GroundControl control;

    /**
     * Creates an unstarted handler.
     *
     * @param name the thread name
     * @param airport the airport whose queues and events are used
     * @param control the airport's shared runway and gate coordinator
     */
    public DepartureHandler(String name, ConcurrentAirport airport, GroundControl control) {
        super(name);
        this.airport = Objects.requireNonNull(airport, "airport");
        this.control = Objects.requireNonNull(control, "control");
    }

    @Override
    public void run() {
        Flight active = null;
        try {
            Flight flight;
            while ((flight = airport.getDepartureQueue().remove()) != null) {
                active = flight;
                control.depart(flight);
                active = null;
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } finally {
            if (active != null) {
                control.abandon(active);
            }
        }
    }
}

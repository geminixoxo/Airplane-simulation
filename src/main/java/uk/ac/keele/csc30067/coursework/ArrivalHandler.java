package uk.ac.keele.csc30067.coursework;

import java.util.Objects;

import uk.ac.keele.csc30067.airport.ConcurrentAirport;
import uk.ac.keele.csc30067.airport.DepartureFlight;
import uk.ac.keele.csc30067.airport.Flight;

/**
 * Lands and services arrivals until the landing queue is closed and empty.
 *
 * @author 24038129
 */
public final class ArrivalHandler extends Thread {
    private final ConcurrentAirport airport;
    private final GroundControl control;

    /**
     * Creates an unstarted handler.
     *
     * @param name the thread name
     * @param airport the airport whose queues and events are used
     * @param control the airport's shared runway and gate coordinator
     */
    public ArrivalHandler(String name, ConcurrentAirport airport, GroundControl control) {
        super(name);
        this.airport = Objects.requireNonNull(airport, "airport");
        this.control = Objects.requireNonNull(control, "control");
    }

    @Override
    public void run() {
        Flight active = null;
        try {
            Flight flight;
            while ((flight = airport.getLandingQueue().remove()) != null) {
                active = flight;
                control.land(flight);
                control.service(flight);
                airport.getDepartureQueue().add(DepartureFlight.turnaround(flight));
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

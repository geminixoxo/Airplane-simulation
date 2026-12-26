package uk.ac.keele.csc30067.coursework;

import java.util.Objects;

import uk.ac.keele.csc30067.airport.ConcurrentAirport;
import uk.ac.keele.csc30067.airport.DepartureFlight;
import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.SimulationParameters;

/**
 * Lands and services arrivals until the landing queue is closed and empty.
 *
 * @author xxxxxxxx
 */
public final class ArrivalHandler extends Thread {
    private final ConcurrentAirport airport;

    /**
     * Creates an unstarted handler.
     *
     * @param name the thread name
     * @param airport the airport whose queues and events are used
     */
    public ArrivalHandler(String name, ConcurrentAirport airport) {
        super(name);
        this.airport = Objects.requireNonNull(airport, "airport");
    }

    @Override
    public void run() {
        try {
            Flight flight;
            while ((flight = airport.getLandingQueue().remove()) != null) {
                Thread.sleep(SimulationParameters.toMillis(SimulationParameters.LANDING_MINUTES));
                airport.printLanded(flight);
                Thread.sleep(SimulationParameters.toMillis(SimulationParameters.SERVICE_MINUTES));
                airport.printServiced(flight);
                airport.getDepartureQueue().add(DepartureFlight.turnaround(flight));
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}

package uk.ac.keele.csc30067.coursework;

import java.util.Objects;

import uk.ac.keele.csc30067.airport.ConcurrentAirport;
import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.SimulationParameters;

/**
 * Sends off departures until the departure queue is closed and empty.
 *
 * @author xxxxxxxx
 */
public final class DepartureHandler extends Thread {
    private final ConcurrentAirport airport;

    /**
     * Creates an unstarted handler.
     *
     * @param name the thread name
     * @param airport the airport whose queues and events are used
     */
    public DepartureHandler(String name, ConcurrentAirport airport) {
        super(name);
        this.airport = Objects.requireNonNull(airport, "airport");
    }

    @Override
    public void run() {
        try {
            Flight flight;
            while ((flight = airport.getDepartureQueue().remove()) != null) {
                Thread.sleep(SimulationParameters.toMillis(SimulationParameters.TAKE_OFF_MINUTES));
                airport.printTakenOff(flight, 0);
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}

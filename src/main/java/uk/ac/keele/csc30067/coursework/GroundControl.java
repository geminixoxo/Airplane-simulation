package uk.ac.keele.csc30067.coursework;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import uk.ac.keele.csc30067.airport.ConcurrentAirport;
import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.SimulationParameters;

/**
 * Coordinates runway admission and gate ownership without holding a monitor
 * during station work. An arrival reserves its destination gate together with
 * the runway, avoiding a runway-to-occupied-gate dependency. A departure keeps
 * its gate until runway admission. Requests for a gate are served in arrival
 * order, and runway departures are protected by the overtaking limit.
 *
 * @author 24038129
 */
public final class GroundControl {
    private final ConcurrentAirport airport;
    private final String[] gateOwners;
    private final List<Request> arrivals = new ArrayList<>();
    private final List<Request> departures = new ArrayList<>();
    private boolean runwayBusy;

    /**
     * Creates the shared coordinator for one airport.
     *
     * @param airport the airport whose stations are controlled
     */
    public GroundControl(ConcurrentAirport airport) {
        this.airport = Objects.requireNonNull(airport, "airport");
        gateOwners = new String[airport.getNumGates()];
    }

    /**
     * Reserves a gate and the runway, lands, and leaves the flight at its gate.
     *
     * @param flight the arrival
     * @throws InterruptedException if interrupted while waiting or landing
     */
    void land(Flight flight) throws InterruptedException {
        admitArrival(flight);
        boolean docked = false;
        try {
            airport.getRunway().work(SimulationParameters.LANDING_MINUTES);
            airport.printLanded(flight);
            docked = true;
        } finally {
            synchronized (this) {
                runwayBusy = false;
                if (!docked) {
                    abandon(flight);
                }
                notifyAll();
            }
        }
    }

    /**
     * Services a docked flight while retaining ownership of its gate.
     *
     * @param flight the docked arrival
     * @throws InterruptedException if interrupted during servicing
     */
    void service(Flight flight) throws InterruptedException {
        synchronized (this) {
            requireOwner(flight);
        }
        airport.getGate(flight.getGate()).work(SimulationParameters.SERVICE_MINUTES);
        airport.printServiced(flight);
    }

    /**
     * Moves a departure from its gate onto the runway, then sends it off.
     *
     * @param flight the serviced departure
     * @throws InterruptedException if interrupted while waiting or taking off
     */
    void depart(Flight flight) throws InterruptedException {
        int overtakes = admitDeparture(flight);
        try {
            airport.getRunway().work(SimulationParameters.TAKE_OFF_MINUTES);
            airport.printTakenOff(flight, overtakes);
        } finally {
            synchronized (this) {
                runwayBusy = false;
                notifyAll();
            }
        }
    }

    /**
     * Releases the gate of an interrupted flight, if it still owns it.
     *
     * @param flight the interrupted flight
     */
    synchronized void abandon(Flight flight) {
        int gate = flight.getGate();
        if (flight.getCallsign().equals(gateOwners[gate])) {
            gateOwners[gate] = null;
            notifyAll();
        }
    }

    /**
     * Waits for admission without holding any station. The first request whose
     * assigned gate is available is eligible, preserving order at each gate.
     *
     * @param flight the arrival
     * @throws InterruptedException if interrupted while waiting
     */
    private synchronized void admitArrival(Flight flight) throws InterruptedException {
        Request request = new Request(flight);
        arrivals.add(request);
        try {
            while (runwayBusy || firstReadyArrival() != request
                    || (!departures.isEmpty()
                    && departures.get(0).overtakes >= SimulationParameters.MAX_OVERTAKES)) {
                wait();
            }
            runwayBusy = true;
            gateOwners[flight.getGate()] = flight.getCallsign();
            for (Request departure : departures) {
                departure.overtakes++;
            }
        } finally {
            arrivals.remove(request);
            notifyAll();
        }
    }

    /**
     * Waits at the occupied gate until the runway is free and this departure
     * either has no eligible arrival ahead of it or has reached its limit.
     *
     * @param flight the departure
     * @return the arrivals that actually overtook this waiting departure
     * @throws InterruptedException if interrupted while waiting
     */
    private synchronized int admitDeparture(Flight flight) throws InterruptedException {
        requireOwner(flight);
        Request request = new Request(flight);
        departures.add(request);
        try {
            while (runwayBusy || departures.get(0) != request
                    || (firstReadyArrival() != null
                    && request.overtakes < SimulationParameters.MAX_OVERTAKES)) {
                wait();
            }
            runwayBusy = true;
            gateOwners[flight.getGate()] = null;
            return request.overtakes;
        } finally {
            departures.remove(request);
            notifyAll();
        }
    }

    /**
     * Finds the oldest arrival whose assigned gate is currently available.
     * Called only while holding this coordinator's monitor.
     *
     * @return the first eligible request, or null
     */
    private Request firstReadyArrival() {
        for (Request request : arrivals) {
            if (gateOwners[request.flight.getGate()] == null) {
                return request;
            }
        }
        return null;
    }

    /**
     * Checks that the flight owns its assigned gate.
     *
     * @param flight the flight whose ownership is checked
     */
    private void requireOwner(Flight flight) {
        if (!flight.getCallsign().equals(gateOwners[flight.getGate()])) {
            throw new IllegalStateException("flight does not own its gate");
        }
    }

    /**
     * A runway request and its count of subsequent arrival admissions.
     */
    private static final class Request {
        private final Flight flight;
        private int overtakes;

        /**
         * Creates a request with no overtakes.
         *
         * @param flight the requesting flight
         */
        private Request(Flight flight) {
            this.flight = flight;
        }
    }
}

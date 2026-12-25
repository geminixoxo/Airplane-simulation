/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.coursework;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.FlightQueue;

// TODO: replace xxxxxxxx in the @author tag with your 8-digit Student ID
/**
 * The departure queue (Task 2): departures are ordered by scheduled departure
 * time, then by number of passengers, with more passengers first.
 *
 * <p>
 * This sequential queue has unlimited capacity and never blocks. It accepts
 * any implementation of {@link Flight}.
 *
 * @author xxxxxxxx
 */
public class DepartureQueue implements FlightQueue {
    private static final Comparator<Flight> ORDER = Comparator.comparingInt(Flight::getScheduledTime)
            .thenComparing(Comparator.comparingInt(Flight::getPassengers).reversed());

    private PriorityQueue<Flight> flights = new PriorityQueue<>(ORDER);

    @Override
    public void add(Flight flight) {
        flights.add(flight);
    }

    @Override
    public Flight remove() {
        return flights.poll();
    }

    @Override
    public Flight peek() {
        return flights.peek();
    }

    @Override
    public void tick() {
        flights.forEach(Flight::tick);
        PriorityQueue<Flight> reordered = new PriorityQueue<>(ORDER);
        reordered.addAll(flights);
        flights = reordered;
    }

    @Override
    public int size() {
        return flights.size();
    }

    @Override
    public List<Flight> snapshot() {
        List<Flight> snapshot = new ArrayList<>(flights);
        snapshot.sort(ORDER);
        return snapshot;
    }
}

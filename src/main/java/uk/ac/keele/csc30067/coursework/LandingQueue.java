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
 * The landing queue (Task 2): arrivals are ordered by fuel remaining, then
 * by scheduled arrival time.
 *
 * <p>
 * This sequential queue has unlimited capacity and never blocks. Its order
 * is rebuilt after each tick because different flights may burn fuel at
 * different rates.
 *
 * @author 24038129
 */
public class LandingQueue implements FlightQueue {
    private static final Comparator<Flight> ORDER = Comparator.comparingInt(Flight::getFuelRemaining)
            .thenComparingInt(Flight::getScheduledTime);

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

package uk.ac.keele.csc30067.coursework;

import java.util.List;
import java.util.Objects;

import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.FlightQueue;

/**
 * A bounded monitor around a sequential flight queue, with draining shutdown.
 *
 * @author xxxxxxxx
 */
abstract class BoundedFlightQueue implements FlightQueue {
    private final int capacity;
    private final FlightQueue queue;
    private boolean closed;

    /**
     * Creates a bounded queue using the supplied sequential ordering.
     *
     * @param capacity the positive maximum size
     * @param queue the initially empty sequential queue
     */
    BoundedFlightQueue(int capacity, FlightQueue queue) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
        this.queue = Objects.requireNonNull(queue, "queue");
    }

    @Override
    public synchronized void add(Flight flight) throws InterruptedException {
        Objects.requireNonNull(flight, "flight");
        while (queue.size() == capacity && !closed) {
            wait();
        }
        if (closed) {
            throw new IllegalStateException("queue is closed");
        }
        queue.add(flight);
        notifyAll();
    }

    @Override
    public synchronized Flight remove() throws InterruptedException {
        while (queue.isEmpty() && !closed) {
            wait();
        }
        Flight flight = queue.remove();
        notifyAll();
        return flight;
    }

    @Override
    public synchronized Flight peek() {
        return queue.peek();
    }

    @Override
    public synchronized void tick() {
        queue.tick();
    }

    @Override
    public synchronized int size() {
        return queue.size();
    }

    @Override
    public synchronized List<Flight> snapshot() {
        return queue.snapshot();
    }

    @Override
    public synchronized void close() {
        closed = true;
        notifyAll();
    }
}

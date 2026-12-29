/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.coursework;

// TODO: replace xxxxxxxx in the @author tag with your 8-digit Student ID
/**
 * The departure queue of the concurrent airport (Task 3): same order as the
 * {@link DepartureQueue}, with limited capacity, shared by several threads.
 *
 * <p>
 * Waiters sleep until the queue has room or a flight, or is closed.
 *
 * @author 24038129
 */
public class ConcurrentDepartureQueue extends BoundedFlightQueue {

    /**
     * Creates the queue.
     *
     * @param capacity the maximum number of flights in the queue
     */
    public ConcurrentDepartureQueue(int capacity) {
        super(capacity, new DepartureQueue());
    }
}

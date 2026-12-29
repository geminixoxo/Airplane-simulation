package uk.ac.keele.csc30067.coursework;

import java.util.Objects;

import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.legacy.LegacyInboundRecord;

// TODO: replace xxxxxxxx in the @author tag with your 8-digit Student ID
/**
 * An arriving flight backed by a legacy inbound record.
 * Fuel is converted from kilograms to whole minutes using the record's burn rate.
 *
 * @author 24038129
 */
public final class LegacyFlight implements Flight {
    private final LegacyInboundRecord record;

    /**
     * Adapts an existing legacy record without copying its changing fuel value.
     *
     * @param record the inbound record
     * @throws NullPointerException if the record is null
     */
    public LegacyFlight(LegacyInboundRecord record) {
        this.record = Objects.requireNonNull(record, "record");
    }

    @Override
    public String getCallsign() {
        return record.getFlightCode();
    }

    @Override
    public int getScheduledTime() {
        return record.getEtaMinutes();
    }

    @Override
    public int getFuelRemaining() {
        return Math.floorDiv(record.getFuelOnBoardKg(), record.getBurnRateKgPerMinute());
    }

    @Override
    public int getPassengers() {
        return record.getPaxCount();
    }

    @Override
    public int getGate() {
        return record.getStandNumber();
    }

    @Override
    public void tick() {
        record.setFuelOnBoardKg(record.getFuelOnBoardKg() - record.getBurnRateKgPerMinute());
    }
}

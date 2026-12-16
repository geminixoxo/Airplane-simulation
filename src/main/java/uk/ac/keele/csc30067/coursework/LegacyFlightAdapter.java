package uk.ac.keele.csc30067.coursework;

import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.legacy.LegacyInboundRecord;

final class LegacyFlightAdapter implements Flight {
    private final LegacyInboundRecord record;

    LegacyFlightAdapter(LegacyInboundRecord record) {
        this.record = record;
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
        return record.getFuelOnBoardKg() / record.getBurnRateKgPerMinute();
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

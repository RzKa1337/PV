package com.solartracker.pro.energy

import com.solartracker.pro.core.inverter.*
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant

class LivePowerTest {
    @Test fun onlyFreshPhysicalReadingsAreShownAsMeterValues() {
        val info = InverterInfo("test", "PV", "test", "USB")
        val sample = InverterTelemetry(Instant.EPOCH, "test", PvReading(powerW = 1250.0))
        val live = LiveState(info = info, connection = ConnectionState(status = LinkStatus.ONLINE),
            telemetry = sample, freshness = Freshness.LIVE)
        assertEquals(1.25, live.measuredPvKw!!, 1e-9)
        assertNull(live.copy(info = info.copy(simulated = true)).measuredPvKw)
        assertNull(live.copy(info = null).measuredPvKw)
        assertNull(live.copy(freshness = Freshness.STALE).measuredPvKw)
        assertNull(live.copy(connection = ConnectionState()).measuredPvKw)
        assertNull(live.copy(telemetry = sample.copy(pv = PvReading(powerW = Double.NaN))).measuredPvKw)
        assertEquals(0.0, live.copy(telemetry = sample.copy(pv = PvReading(powerW = 0.0))).measuredPvKw!!, 0.0)
    }
}

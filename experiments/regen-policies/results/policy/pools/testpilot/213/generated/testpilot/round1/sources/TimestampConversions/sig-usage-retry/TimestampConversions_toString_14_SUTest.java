package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.sql.Timestamp;
import static org.junit.Assert.*;

public class TimestampConversions_toString_14_SUTest {

    @Test
    public void testToString() {
        // Arrange – a known Timestamp (2020‑09‑13T12:26:40Z)
        long millis = 1_600_000_000_000L;
        Timestamp ts = new Timestamp(millis);

        // Act – invoke the method under test (no Converter needed for the current implementation)
        String result = TimestampConversions.toString(ts, null);

        // Assert – the method returns the ISO‑8601 representation of the Timestamp
        assertEquals("2020-09-13T12:26:40.000Z", result);

        // Additional check – passing a non‑Timestamp should yield null (per implementation contract)
        Object notATimestamp = new Object();
        assertNull(TimestampConversions.toString(notATimestamp, null));

        // Additional check – passing null should also yield null
        assertNull(TimestampConversions.toString(null, null));
    }
}

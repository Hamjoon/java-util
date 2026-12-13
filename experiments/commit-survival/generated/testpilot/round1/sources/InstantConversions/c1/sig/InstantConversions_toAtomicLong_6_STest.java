package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class InstantConversions_toAtomicLong_6_STest {

    @Test
    public void testToAtomicLong() {
        // ----- Instant conversion -----
        // 2021-01-01T00:00:00.123Z  (epoch second 1609459200, nanos 123_000_000)
        Instant instant = Instant.ofEpochSecond(1609459200L, 123_000_000L);
        AtomicLong atomicFromInstant = InstantConversions.toAtomicLong(instant, null);
        assertNotNull("Conversion from Instant should not be null", atomicFromInstant);
        assertEquals("AtomicLong value should match Instant epoch milli",
                instant.toEpochMilli(), atomicFromInstant.get());

        // ----- Long conversion -----
        Long longValue = 555L;
        AtomicLong atomicFromLong = InstantConversions.toAtomicLong(longValue, null);
        assertNotNull("Conversion from Long should not be null", atomicFromLong);
        assertEquals("AtomicLong value should match Long value",
                longValue.longValue(), atomicFromLong.get());

        // ----- String conversion -----
        String stringValue = "777";
        AtomicLong atomicFromString = InstantConversions.toAtomicLong(stringValue, null);
        assertNotNull("Conversion from String should not be null", atomicFromString);
        assertEquals("AtomicLong value should match parsed String value",
                Long.parseLong(stringValue), atomicFromString.get());

        // ----- Unsupported type handling -----
        try {
            InstantConversions.toAtomicLong(new Object(), null);
            fail("Conversion of an unsupported type should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}

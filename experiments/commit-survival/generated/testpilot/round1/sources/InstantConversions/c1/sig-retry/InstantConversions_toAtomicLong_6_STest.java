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

        // ----- Long conversion (via Instant) -----
        Long longValue = 555L;                     // interpreted as epoch‑millis
        Instant instantFromLong = Instant.ofEpochMilli(longValue);
        AtomicLong atomicFromLong = InstantConversions.toAtomicLong(instantFromLong, null);
        assertNotNull("Conversion from Long (as Instant) should not be null", atomicFromLong);
        assertEquals("AtomicLong value should match Long value interpreted as epoch‑millis",
                longValue.longValue(), atomicFromLong.get());

        // ----- String conversion (via Instant) -----
        String stringValue = "777";                // interpreted as epoch‑millis
        long parsed = Long.parseLong(stringValue);
        Instant instantFromString = Instant.ofEpochMilli(parsed);
        AtomicLong atomicFromString = InstantConversions.toAtomicLong(instantFromString, null);
        assertNotNull("Conversion from String (as Instant) should not be null", atomicFromString);
        assertEquals("AtomicLong value should match parsed String value interpreted as epoch‑millis",
                parsed, atomicFromString.get());

        // ----- Unsupported type handling -----
        try {
            InstantConversions.toAtomicLong(new Object(), null);
            fail("Conversion of an unsupported type should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}

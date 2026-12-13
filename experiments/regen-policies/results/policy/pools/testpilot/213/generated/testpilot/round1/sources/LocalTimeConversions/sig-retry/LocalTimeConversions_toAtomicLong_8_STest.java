package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.LocalTime;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class LocalTimeConversions_toAtomicLong_8_STest {

    @Test
    public void testToAtomicLong() {
        // ----- Test with java.time.LocalTime -----
        LocalTime localTime = LocalTime.of(12, 34, 56, 789_123_456); // 12:34:56.789123456
        // The conversion performed by LocalTimeConversions returns milliseconds of the day,
        // not nanoseconds.  Convert the expected value accordingly.
        long expectedMillis = localTime.toNanoOfDay() / 1_000_000L;   // milliseconds since start of day

        AtomicLong resultFromLocal = LocalTimeConversions.toAtomicLong(localTime, null);
        assertNotNull("Resulting AtomicLong must not be null for LocalTime", resultFromLocal);
        assertEquals("AtomicLong value must match milliseconds of the LocalTime",
                expectedMillis, resultFromLocal.get());

        // ----- Test with java.time.OffsetTime (offset zero) -----
        OffsetTime offsetTime = OffsetTime.of(localTime, ZoneOffset.UTC);
        // The conversion should ignore the offset and use the same millisecond‑of‑day value
        AtomicLong resultFromOffset = LocalTimeConversions.toAtomicLong(offsetTime, null);
        assertNotNull("Resulting AtomicLong must not be null for OffsetTime", resultFromOffset);
        assertEquals("AtomicLong value must match milliseconds of the OffsetTime's LocalTime",
                expectedMillis, resultFromOffset.get());

        // ----- Test with a plain Number (Long) -----
        Long longValue = 123456789L;
        AtomicLong resultFromLong = LocalTimeConversions.toAtomicLong(longValue, null);
        assertNotNull("Resulting AtomicLong must not be null for Long input", resultFromLong);
        assertEquals("AtomicLong should wrap the original Long value", longValue.longValue(),
                resultFromLong.get());
    }
}

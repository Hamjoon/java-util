package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class InstantConversions_toAtomicLong_6_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Convert a java.time.Instant (epoch milli) to AtomicLong
        Instant instant = Instant.ofEpochMilli(123_456_789L);
        AtomicLong atomicFromInstant = InstantConversions.toAtomicLong(instant, null);
        assertNotNull("AtomicLong should not be null for Instant input", atomicFromInstant);
        assertEquals("AtomicLong value should match Instant epoch milli", 123_456_789L, atomicFromInstant.get());

        // 2. Convert a Number (Long) to AtomicLong
        Long longNumber = 987_654_321L;
        AtomicLong atomicFromNumber = InstantConversions.toAtomicLong(longNumber, null);
        assertNotNull("AtomicLong should not be null for Number input", atomicFromNumber);
        assertEquals("AtomicLong value should match Number longValue()", 987_654_321L, atomicFromNumber.get());

        // 3. Convert a numeric String to AtomicLong
        String numericString = "555";
        AtomicLong atomicFromString = InstantConversions.toAtomicLong(numericString, null);
        assertNotNull("AtomicLong should not be null for numeric String input", atomicFromString);
        assertEquals("AtomicLong value should match parsed String value", 555L, atomicFromString.get());

        // 4. Null input should result in null output (no conversion)
        AtomicLong atomicFromNull = InstantConversions.toAtomicLong(null, null);
        assertNull("AtomicLong should be null when input is null", atomicFromNull);
    }
}

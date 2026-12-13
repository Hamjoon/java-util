package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import org.junit.Test;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class OffsetTimeConversions_toAtomicInteger_8_STest {

    @Test
    public void testToAtomicInteger() {
        // Arrange: create an OffsetTime representing 12:34:56 at UTC offset
        OffsetTime offsetTime = OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC);
        // Expected epoch‑millisecond for 1970‑01‑01T12:34:56Z is (12*3600 + 34*60 + 56) * 1000 = 45296000
        int expected = (12 * 3600 + 34 * 60 + 56) * 1000;

        // Act: convert using the static method (converter argument is not needed for this conversion)
        AtomicInteger result = OffsetTimeConversions.toAtomicInteger(offsetTime, null);

        // Assert: result is not null and holds the expected int value
        assertNotNull("Resulting AtomicInteger should not be null", result);
        assertEquals("AtomicInteger should contain the correct epoch millisecond value", expected, result.get());

        // Additional sanity: passing a non‑OffsetTime should return null
        assertNull("Conversion of an unsupported type should return null",
                OffsetTimeConversions.toAtomicInteger("not an OffsetTime", null));

        // Additional sanity: passing null should also return null
        assertNull("Conversion of null should return null",
                OffsetTimeConversions.toAtomicInteger(null, null));
    }
}

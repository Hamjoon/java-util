package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link ZonedDateTimeConversions#toAtomicLong(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toAtomicLong_8_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneId.of("UTC"));
        long expectedMillis = zdt.toInstant().toEpochMilli();

        // Act: convert using the static method (converter is not needed for this conversion)
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(zdt, (Converter) null);

        // Assert: the AtomicLong contains the expected epoch‑millisecond value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong value should match the epoch milliseconds of the ZonedDateTime",
                     expectedMillis, result.get());
    }
}

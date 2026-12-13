package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class DoubleConversions_toInstant_1_STest {

    @Test
    public void testToInstant() {
        // ----- conversion from a Double (epoch seconds with fractional part) -----
        Double epochDouble = 1622548800.123456789; // 2021‑06‑01T12:00:00.123456789Z

        long seconds = epochDouble.longValue(); // 1622548800

        // Use the same rounding strategy that DoubleConversions.toInstant uses.
        // The library rounds the nanosecond part, so we must do the same here.
        long nanos = Math.round((epochDouble - seconds) * 1_000_000_000L);

        Instant expected = Instant.ofEpochSecond(seconds, nanos);

        // the library method should ignore the Converter argument for numeric input
        Instant fromDouble = DoubleConversions.toInstant(epochDouble, (Converter) null);
        assertEquals("Double should be converted to the correct Instant", expected, fromDouble);

        // ----- conversion when the source object is already an Instant -----
        Instant now = Instant.now();
        Instant fromInstant = DoubleConversions.toInstant(now, (Converter) null);
        // The method should return the same instance (or an equal one) without alteration
        assertSame("When the source is already an Instant the same instance should be returned", now, fromInstant);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;

public class DoubleConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // The method does not use the Converter, but we provide a mock to satisfy the signature.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Simple whole number
        Double d1 = 0.0;
        Instant expected1 = Instant.ofEpochSecond(0, 0);
        assertEquals("0.0 should map to epoch second 0", expected1,
                DoubleConversions.toInstant(d1, converter));

        // 2. Positive value with fractional part
        Double d2 = 1.5;
        Instant expected2 = Instant.ofEpochSecond(1, 500_000_000);
        assertEquals("1.5 should map to 1 second + 500,000,000 nanos", expected2,
                DoubleConversions.toInstant(d2, converter));

        // 3. Negative value with fractional part (checks normalization of negative nanos)
        Double d3 = -2.3;
        // -2.3 = -3 + 0.7 seconds => epoch second -3, nanos 700,000,000
        Instant expected3 = Instant.ofEpochSecond(-3, 700_000_000);
        assertEquals("-2.3 should normalize to -3 seconds + 700,000,000 nanos", expected3,
                DoubleConversions.toInstant(d3, converter));

        // 4. Large value with many decimal places
        Double d4 = 123456789.987654321;
        long seconds4 = 123456789L;
        long nanos4 = Math.round((d4 - seconds4) * 1_000_000_000);
        Instant expected4 = Instant.ofEpochSecond(seconds4, nanos4);
        assertEquals("Large double with fractional part", expected4,
                DoubleConversions.toInstant(d4, converter));

        // 5. Rounding that causes nanosecond overflow (should carry into the seconds field)
        Double d5 = 1.9999999995; // fractional part .9999999995 rounds to 1_000_000_000 nanos
        Instant expected5 = Instant.ofEpochSecond(2, 0); // 1 sec + overflow = 2 sec, 0 nanos
        assertEquals("Rounding overflow should increment seconds", expected5,
                DoubleConversions.toInstant(d5, converter));
    }
}

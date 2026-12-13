package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.Instant;

public class DoubleConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: create a mock Converter (the implementation does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Simple whole number
        Double d1 = 0.0;
        Instant expected1 = Instant.ofEpochSecond(0, 0);
        assertEquals("Instant for 0.0", expected1, DoubleConversions.toInstant(d1, mockConverter));

        // 2. Positive fractional value
        Double d2 = 1.5; // 1 second + 0.5 sec
        Instant expected2 = Instant.ofEpochSecond(1, 500_000_000);
        assertEquals("Instant for 1.5", expected2, DoubleConversions.toInstant(d2, mockConverter));

        // 3. Negative fractional value (checks truncation toward zero and normalization)
        Double d3 = -1.5; // (long)-1.5 == -1, fractional part -0.5
        // Expected normalized instant: -2 seconds + 500_000_000 nanos
        Instant expected3 = Instant.ofEpochSecond(-2, 500_000_000);
        assertEquals("Instant for -1.5", expected3, DoubleConversions.toInstant(d3, mockConverter));

        // 4. Rounding edge case: just under half a nanosecond should round to 0
        Double d4 = 2.0000000004; // fractional part 0.0000000004 * 1e9 = 0.4 -> round to 0
        Instant expected4 = Instant.ofEpochSecond(2, 0);
        assertEquals("Instant for 2.0000000004 (round down)", expected4, DoubleConversions.toInstant(d4, mockConverter));

        // 5. Rounding edge case: just over half a nanosecond should round to 1
        Double d5 = 2.0000000005; // fractional part 0.0000000005 * 1e9 = 0.5 -> round to 1
        Instant expected5 = Instant.ofEpochSecond(2, 1);
        assertEquals("Instant for 2.0000000005 (round up)", expected5, DoubleConversions.toInstant(d5, mockConverter));

        // 6. Large value
        Double d6 = 1_600_000_000.123456789; // typical epoch seconds with nanos
        long secs6 = 1_600_000_000L;
        long nanos6 = Math.round((d6 - secs6) * 1_000_000_000);
        Instant expected6 = Instant.ofEpochSecond(secs6, nanos6);
        assertEquals("Instant for large value", expected6, DoubleConversions.toInstant(d6, mockConverter));
    }
}

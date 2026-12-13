package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import java.math.BigDecimal;

public class DurationConversions_toBigDecimal_6_STest {

    @Test
    public void testToBigDecimal() {
        // Verify conversion of a java.time.Duration (2500 ms = 2.5 seconds)
        Duration duration = Duration.ofMillis(2500);
        BigDecimal bd = DurationConversions.toBigDecimal(duration, null);
        assertNotNull("Result should not be null for a valid Duration", bd);
        // DurationConversions returns a scale of 9 (nanoseconds), so we compare against the same scale.
        assertEquals("Duration of 2500 ms should be converted to 2.5",
                     new BigDecimal("2.500000000"), bd);

        // Verify conversion of a whole‑second Duration
        Duration wholeSeconds = Duration.ofSeconds(3);
        BigDecimal bdWhole = DurationConversions.toBigDecimal(wholeSeconds, null);
        // Whole seconds are also represented with scale 9.
        assertEquals("Duration of 3 seconds should be converted to 3",
                     new BigDecimal("3.000000000"), bdWhole);

        // Verify that a null source returns null (no conversion performed)
        assertNull("Null source should yield null",
                   DurationConversions.toBigDecimal(null, null));
    }
}

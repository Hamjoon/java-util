package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class DoubleConversions_toDuration_12_STest {

    @Test
    public void testToDuration() {
        // Whole‑number conversion – should become an exact number of seconds
        Duration whole = DoubleConversions.toDuration(5.0, null);
        assertEquals(Duration.ofSeconds(5), whole);

        // Fractional double – the integral part becomes seconds,
        // the fractional part is converted to nanoseconds
        Duration fractional = DoubleConversions.toDuration(2.5, null);
        assertEquals(Duration.ofSeconds(2, 500_000_000), fractional);

        // Another fractional example to verify nanosecond calculation
        Duration another = DoubleConversions.toDuration(123.456, null);
        assertEquals(Duration.ofSeconds(123, 456_000_000), another);
    }
}

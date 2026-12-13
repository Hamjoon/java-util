package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;

public class TimestampConversions_toDouble_1_SBTest {

    @Test
    public void testToDouble() {
        // Create a Duration representing 5.5 seconds (5 seconds + 500,000,000 nanoseconds)
        Duration duration = Duration.ofSeconds(5, 500_000_000L);
        // Convert the Duration to a double using the method under test
        double result = TimestampConversions.toDouble(duration, null);
        // Verify that the conversion yields the expected double value
        assertEquals(5.5, result, 1e-9);
    }
}

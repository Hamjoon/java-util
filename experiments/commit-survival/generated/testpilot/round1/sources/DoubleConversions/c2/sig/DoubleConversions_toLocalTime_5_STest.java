package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;

/**
 * Tests for {@link DoubleConversions#toLocalTime(Object, Converter)}.
 */
public class DoubleConversions_toLocalTime_5_STest {

    @Test
    public void testToLocalTime() {
        // The Double value is interpreted as a number of seconds since midnight.
        // 3661.5 seconds = 1 hour, 1 minute, 1.5 seconds.
        Double source = 3661.5;
        LocalTime expected = LocalTime.of(1, 1, 1, 500_000_000); // 1 hour, 1 minute, 1 second + 0.5s

        LocalTime actual = DoubleConversions.toLocalTime(source, null);

        assertEquals("The conversion from Double (seconds) to LocalTime is incorrect.", expected, actual);
    }
}

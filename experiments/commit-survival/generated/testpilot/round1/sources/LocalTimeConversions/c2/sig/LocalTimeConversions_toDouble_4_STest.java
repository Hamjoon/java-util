package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;

public class LocalTimeConversions_toDouble_4_STest {

    @Test
    public void testToDouble() {
        // LocalTime of 01:30:15.500 (1 hour, 30 minutes, 15.5 seconds)
        LocalTime time = LocalTime.of(1, 30, 15, 500_000_000);
        // Expected total seconds since midnight as a double
        double expected = 1 * 3600d + 30 * 60d + 15.5d; // 5415.5

        double actual = LocalTimeConversions.toDouble(time, null);

        assertEquals("LocalTime should be converted to total seconds as double", expected, actual, 1e-9);
    }
}

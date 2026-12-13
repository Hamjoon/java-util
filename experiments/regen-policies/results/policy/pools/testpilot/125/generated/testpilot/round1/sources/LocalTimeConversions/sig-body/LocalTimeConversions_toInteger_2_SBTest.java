package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;

public class LocalTimeConversions_toInteger_2_SBTest {

    @Test
    public void testToInteger() {
        // Test a typical time (01:02:03.004)
        LocalTime time = LocalTime.of(1, 2, 3, 4_000_000); // 4 ms = 4_000_000 ns
        int expected = (int) (time.toNanoOfDay() / 1_000_000);
        int actual = LocalTimeConversions.toInteger(time, (Converter) null);
        assertEquals("Milliseconds of day should match calculated value", expected, actual);

        // Test midnight (00:00:00.000) – edge case should return 0
        LocalTime midnight = LocalTime.MIDNIGHT;
        assertEquals("Midnight should convert to 0 milliseconds", 0,
                LocalTimeConversions.toInteger(midnight, (Converter) null));

        // Test a time with maximum nanosecond precision (23:59:59.999999999)
        LocalTime max = LocalTime.of(23, 59, 59, 999_999_999);
        int maxExpected = (int) (max.toNanoOfDay() / 1_000_000);
        int maxActual = LocalTimeConversions.toInteger(max, (Converter) null);
        assertEquals("Maximum time should convert correctly", maxExpected, maxActual);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalTime;

public class LocalTimeConversions_toInteger_2_SBTest {

    @Test
    public void testToInteger() {
        // Normal conversion test
        LocalTime lt = LocalTime.of(12, 34, 56, 789_000_000); // 12:34:56.789
        int expected = (int) (lt.toNanoOfDay() / 1_000_000);
        int result = LocalTimeConversions.toInteger(lt, Mockito.mock(Converter.class));
        assertEquals("Conversion of LocalTime to milliseconds failed", expected, result);

        // Edge case: midnight should be zero milliseconds
        LocalTime midnight = LocalTime.MIDNIGHT;
        assertEquals("Midnight should convert to 0 milliseconds", 0,
                LocalTimeConversions.toInteger(midnight, null));

        // Invalid type should throw ClassCastException
        try {
            LocalTimeConversions.toInteger("not a LocalTime", null);
            fail("Expected ClassCastException when passing a non‑LocalTime object");
        } catch (ClassCastException e) {
            // Expected exception
        }
    }
}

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
        // 1. Midnight should be 0 milliseconds.
        LocalTime midnight = LocalTime.MIDNIGHT;
        int midnightResult = LocalTimeConversions.toInteger(midnight, Mockito.mock(Converter.class));
        assertEquals("Midnight should convert to 0 ms", 0, midnightResult);

        // 2. Arbitrary time with nanosecond component.
        LocalTime arbitrary = LocalTime.of(13, 45, 30, 123_456_789); // 13:45:30.123456789
        long nanosArb = arbitrary.toNanoOfDay();
        int expectedArb = (int) (nanosArb / 1_000_000);
        int arbResult = LocalTimeConversions.toInteger(arbitrary, null);
        assertEquals("Arbitrary time conversion mismatch", expectedArb, arbResult);

        // 3. Time just before the next day (23:59:59.999).
        LocalTime nearEnd = LocalTime.of(23, 59, 59, 999_000_000); // 23:59:59.999
        int expectedNearEnd = (int) (nearEnd.toNanoOfDay() / 1_000_000);
        int nearEndResult = LocalTimeConversions.toInteger(nearEnd, null);
        assertEquals("Near‑end‑of‑day conversion mismatch", expectedNearEnd, nearEndResult);

        // 4. Passing a non‑LocalTime should throw ClassCastException.
        try {
            LocalTimeConversions.toInteger("not a LocalTime", null);
            fail("Expected ClassCastException when converting a non‑LocalTime object");
        } catch (ClassCastException expected) {
            // Expected exception – test passes.
        }
    }
}

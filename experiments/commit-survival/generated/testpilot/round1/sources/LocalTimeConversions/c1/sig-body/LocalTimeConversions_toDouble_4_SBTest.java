package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.LocalTime;

public class LocalTimeConversions_toDouble_4_SBTest {

    @Test
    public void testToDouble() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // 1. Midnight should convert to 0.0 seconds
        LocalTime midnight = LocalTime.MIDNIGHT;
        double midnightResult = LocalTimeConversions.toDouble(midnight, converter);
        assertEquals("Midnight should be 0.0 seconds", 0.0, midnightResult, 0.0);

        // 2. Arbitrary time with nanoseconds – verify precise conversion
        LocalTime arbitrary = LocalTime.of(12, 34, 56, 789_123_456);
        double expected = arbitrary.toNanoOfDay() / 1_000_000_000.0;
        double arbitraryResult = LocalTimeConversions.toDouble(arbitrary, converter);
        assertEquals("Arbitrary time conversion mismatch", expected, arbitraryResult, 1e-12);

        // 3. Passing a non‑LocalTime object should result in a ClassCastException
        try {
            LocalTimeConversions.toDouble("not a LocalTime", converter);
            fail("Expected ClassCastException when converting a non‑LocalTime object");
        } catch (ClassCastException ignored) {
            // Expected path
        }
    }
}

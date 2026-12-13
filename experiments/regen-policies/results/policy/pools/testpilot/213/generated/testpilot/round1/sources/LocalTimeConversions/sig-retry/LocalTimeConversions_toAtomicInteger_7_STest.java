package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalTimeConversions#toAtomicInteger(Object, Converter)}.
 */
public class LocalTimeConversions_toAtomicInteger_7_STest {

    @Test
    public void testToAtomicInteger() {
        // Arrange – a known LocalTime and a mock Converter (the conversion logic does not use it)
        LocalTime time = LocalTime.of(1, 2, 3, 0); // 01:02:03 → 1*3600 + 2*60 + 3 = 3723 seconds
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the LocalTime to an AtomicInteger
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(time, mockConverter);

        // Assert – the conversion yields a non‑null AtomicInteger with the expected value
        assertNotNull("Result should not be null for a valid LocalTime", result);
        // LocalTimeConversions returns the total milliseconds of the day, not seconds
        assertEquals("AtomicInteger should contain the total milliseconds of the day",
                     3_723_000, result.get());

        // Additional sanity check – a null source should produce a null result
        AtomicInteger nullResult = LocalTimeConversions.toAtomicInteger(null, mockConverter);
        assertNull("Result should be null when the source object is null", nullResult);
    }
}

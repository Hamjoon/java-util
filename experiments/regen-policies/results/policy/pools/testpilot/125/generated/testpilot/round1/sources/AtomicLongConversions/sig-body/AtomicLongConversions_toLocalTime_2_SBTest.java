package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

public class AtomicLongConversions_toLocalTime_2_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a known atomic long value and a mock Converter
        long epochNanos = 12_345_678L;               // any arbitrary long value
        AtomicLong atomicLong = new AtomicLong(epochNanos);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – call the method under test
        LocalTime actual = AtomicLongConversions.toLocalTime(atomicLong, mockConverter);

        // Expected – delegate directly to LongConversions with the same primitive value
        LocalTime expected = LongConversions.toLocalTime(epochNanos, mockConverter);

        // Assert – the results must be identical
        assertEquals("AtomicLongConversions should delegate to LongConversions unchanged", expected, actual);

        // Additional check – passing a non‑AtomicLong should result in a ClassCastException
        try {
            AtomicLongConversions.toLocalTime("not an atomic long", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicLong");
        } catch (ClassCastException e) {
            // expected path
        }
    }
}

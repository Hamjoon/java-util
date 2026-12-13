package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toDouble(Object, Converter)}.
 */
public class InstantConversions_toDouble_5_SDTest {

    @Test
    public void testToDouble() {
        // Arrange – a mock Converter that should never be invoked by toDouble
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Convert a java.time.Instant with sub‑second precision
        Instant instant = Instant.ofEpochSecond(10, 500_000_000); // 10.5 seconds since epoch
        double instantResult = InstantConversions.toDouble(instant, mockConverter);
        assertEquals("Instant should be converted to seconds with nanosecond precision",
                     10.5, instantResult, 1e-12);

        // 2) Convert a java.util.Date (millisecond precision)
        Date date = new Date(10_500L); // 10.5 seconds since epoch
        double dateResult = InstantConversions.toDouble(date, mockConverter);
        assertEquals("Date should be converted to seconds with millisecond precision",
                     10.5, dateResult, 1e-12);

        // Verify that the mock Converter was never used – toDouble should handle the types directly
        Mockito.verifyZeroInteractions(mockConverter);
    }
}

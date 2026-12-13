package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toDouble(Object, Converter)}.
 */
public class InstantConversions_toDouble_5_SDTest {

    @Test
    public void testToDouble() {
        // ----- Test conversion of a java.time.Instant -----
        // Instant representing 10 seconds and 500,000,000 nanoseconds = 10.5 seconds
        Instant instant = Instant.ofEpochSecond(10, 500_000_000L);
        double expected = 10.5d;
        double actual = InstantConversions.toDouble(instant, null);
        assertEquals("Instant should be converted to seconds with sub‑second precision",
                expected, actual, 1e-12);

        // ----- Test fallback to a Converter for an unsupported type -----
        Object unsupported = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter returning a Double when asked to convert the unsupported object
        Mockito.when(mockConverter.convert(Mockito.eq(Double.class), Mockito.eq(unsupported)))
               .thenReturn(42.0d);

        double fallbackResult = InstantConversions.toDouble(unsupported, mockConverter);
        assertEquals("Fallback conversion should delegate to the provided Converter",
                42.0d, fallbackResult, 0.0);
    }
}

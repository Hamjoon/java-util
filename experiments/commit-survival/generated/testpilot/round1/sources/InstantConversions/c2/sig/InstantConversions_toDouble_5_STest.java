package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // ----- 1. Direct Instant conversion -----
        // Instant representing 1 000 seconds and 500 000 000 nanoseconds (i.e. 1000.5 seconds)
        Instant instant = Instant.ofEpochSecond(1_000L, 500_000_000L);
        // Expected double is epoch‑seconds with fractional part derived from nanos
        double expected = 1_000L + 500_000_000L / 1_000_000_000d; // 1000.5
        double actual = InstantConversions.toDouble(instant, null);
        assertEquals("Instant should be converted to its epoch‑second representation as double",
                     expected, actual, 0.0);

        // ----- 2. Non‑Instant values are delegated to the supplied Converter -----
        Converter mockConverter = mock(Converter.class);
        // Simulate conversion of a String to Double via the mock
        when(mockConverter.convert("123.45", Double.class)).thenReturn(123.45);
        double delegated = InstantConversions.toDouble("123.45", mockConverter);
        assertEquals("Non‑Instant values must be delegated to the provided Converter",
                     123.45, delegated, 0.0);
        // Verify that the mock was invoked exactly once with the expected arguments
        verify(mockConverter, times(1)).convert("123.45", Double.class);
    }
}

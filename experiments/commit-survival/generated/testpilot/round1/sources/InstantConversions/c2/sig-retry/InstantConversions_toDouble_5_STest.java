package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toDouble_5_STest {

    @Test
    public void testToDouble_WithInstant() {
        // ----- 1. Direct Instant conversion -----
        // Instant representing 1 000 seconds and 500 000 000 nanoseconds (i.e. 1000.5 seconds)
        Instant instant = Instant.ofEpochSecond(1_000L, 500_000_000L);
        // Expected double is epoch‑seconds with fractional part derived from nanos
        double expected = 1_000L + 500_000_000L / 1_000_000_000d; // 1000.5
        double actual = InstantConversions.toDouble(instant, null);
        assertEquals("Instant should be converted to its epoch‑second representation as double",
                     expected, actual, 0.0);
    }

    @Test
    public void testToDouble_WithNonInstant_DelegationFails() {
        // ----- 2. Non‑Instant values are *not* handled by InstantConversions.toDouble -----
        // The current implementation casts the value to Instant before any delegation,
        // which results in a ClassCastException for non‑Instant arguments.
        // The test therefore verifies that this exception is thrown.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert("123.45", Double.class)).thenReturn(123.45);

        try {
            InstantConversions.toDouble("123.45", mockConverter);
            fail("Expected ClassCastException when passing a non‑Instant value");
        } catch (ClassCastException e) {
            // expected path – verify that the mock was never invoked because the cast fails first
            verify(mockConverter, never()).convert(anyString(), eq(Double.class));
        }
    }
}

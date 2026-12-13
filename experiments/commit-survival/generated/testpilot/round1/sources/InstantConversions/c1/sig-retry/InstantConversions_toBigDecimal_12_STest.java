package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.Instant;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class InstantConversions_toBigDecimal_12_STest {

    @Test
    public void testToBigDecimal() {
        // ----- 1. Direct Instant conversion -----
        // Instant representing 5.5 seconds since the epoch (5 seconds + 500,000,000 nanos)
        Instant instant = Instant.ofEpochSecond(5, 500_000_000L);
        BigDecimal fromInstant = InstantConversions.toBigDecimal(instant, null);
        // Expected BigDecimal is the exact epoch‑seconds value with fractional nanos (scale 9)
        assertEquals(new BigDecimal("5.500000000"), fromInstant);

        // ----- 2. Delegation to a Converter for non‑Instant values -----
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal expected = new BigDecimal("42.42");
        // The mock is programmed to return 'expected' for any input when asked for a BigDecimal
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(BigDecimal.class)))
               .thenReturn(expected);

        Object nonInstant = "some non‑Instant value";
        BigDecimal fromNonInstant = InstantConversions.toBigDecimal(nonInstant, mockConverter);

        // The method should return exactly what the mock converter supplied
        assertSame(expected, fromNonInstant);
        // Verify that the converter was invoked with the correct arguments
        Mockito.verify(mockConverter).convert(nonInstant, BigDecimal.class);
    }
}

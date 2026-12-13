package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;

public class BigDecimalConversions_toInstant_2_SBTest {

    @Test
    public void testToInstant() {
        // Test a value with fractional seconds (nanosecond precision)
        BigDecimal withFraction = new BigDecimal("1622547801.123456789");
        Instant expectedWithFraction = Instant.ofEpochSecond(1622547801L, 123456789L);
        Instant actualWithFraction = BigDecimalConversions.toInstant(withFraction, null);
        assertEquals("Instant should match for BigDecimal with fractional part", expectedWithFraction, actualWithFraction);

        // Test a whole‑second value; the converter argument is ignored, but we pass a mock to prove it
        BigDecimal wholeSeconds = new BigDecimal("10");
        Instant expectedWhole = Instant.ofEpochSecond(10L, 0L);
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant actualWhole = BigDecimalConversions.toInstant(wholeSeconds, mockConverter);
        assertEquals("Instant should match for whole‑second BigDecimal", expectedWhole, actualWhole);
    }
}

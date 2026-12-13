package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalTime;

import static org.junit.Assert.assertEquals;

public class BigDecimalConversions_toLocalTime_4_STest {

    @Test
    public void testToLocalTime() {
        // Converter is not used by the implementation for BigDecimal → LocalTime,
        // but we provide a mock to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 12:34:56.123456789  -> 12*3600 + 34*60 + 56 = 45296 seconds
        // fractional part .123456789 represents 123,456,789 nanoseconds
        BigDecimal bdWithNanos = new BigDecimal("45296.123456789");
        LocalTime resultWithNanos = BigDecimalConversions.toLocalTime(bdWithNanos, mockConverter);
        LocalTime expectedWithNanos = LocalTime.of(12, 34, 56, 123_456_789);
        assertEquals("Conversion with fractional seconds failed", expectedWithNanos, resultWithNanos);

        // Whole‑second value should map to the same time with zero nanos
        BigDecimal bdWhole = new BigDecimal("0");
        LocalTime resultWhole = BigDecimalConversions.toLocalTime(bdWhole, mockConverter);
        LocalTime expectedWhole = LocalTime.MIDNIGHT;
        assertEquals("Conversion of zero seconds failed", expectedWhole, resultWhole);
    }
}

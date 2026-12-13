package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.Assert.*;

public class DurationConversions_toBigDecimal_6_STest {

    @Test
    public void testToBigDecimal() {
        // 1. Convert a java.time.Duration (2 seconds + 500,000,000 nanos = 2.5 seconds)
        Duration duration = Duration.ofSeconds(2, 500_000_000);
        BigDecimal fromDuration = DurationConversions.toBigDecimal(duration, null);
        // DurationConversions returns a scale of 9 for nanosecond precision
        assertEquals(new BigDecimal("2.500000000"), fromDuration);

        // 2. Convert a plain Number (Integer)
        Integer intValue = 7;
        BigDecimal fromInteger = DurationConversions.toBigDecimal(intValue, null);
        assertEquals(new BigDecimal("7"), fromInteger);

        // 3. Convert a numeric String
        String numericString = "3.1415";
        BigDecimal fromString = DurationConversions.toBigDecimal(numericString, null);
        assertEquals(new BigDecimal("3.1415"), fromString);

        // 4. Fallback to the supplied Converter for an unsupported type
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal expected = new BigDecimal("99.99");
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(BigDecimal.class)))
               .thenReturn(expected);

        BigDecimal fromUnknown = DurationConversions.toBigDecimal(unknown, mockConverter);
        assertSame("Result should be the exact instance returned by the mock converter", expected, fromUnknown);
        Mockito.verify(mockConverter).convert(unknown, BigDecimal.class);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.math.BigDecimal;
import org.mockito.Mockito;

public class LocalTimeConversions_toBigDecimal_6_STest {

    @Test
    public void testToBigDecimal() {
        // ----- 1. Direct conversion of a LocalTime instance -----
        // 12:34:56.789123456  ->  45296.789123456 seconds since midnight
        LocalTime time = LocalTime.of(12, 34, 56, 789_123_456);
        BigDecimal expected = new BigDecimal("45296.789123456");

        // The method should handle the LocalTime without needing a Converter
        BigDecimal actual = LocalTimeConversions.toBigDecimal(time, null);
        assertEquals("LocalTime should be converted to the correct BigDecimal representation",
                     expected, actual);

        // ----- 2. Delegation to the provided Converter for non‑LocalTime objects -----
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "123.45";
        BigDecimal delegatedResult = new BigDecimal("123.45");

        // Configure the mock to return the expected BigDecimal when asked to convert the String
        Mockito.when(mockConverter.convert(source, BigDecimal.class)).thenReturn(delegatedResult);

        // The method should delegate to the mock Converter
        BigDecimal actualDelegated = LocalTimeConversions.toBigDecimal(source, mockConverter);
        assertSame("Result should be the exact instance returned by the mock Converter",
                   delegatedResult, actualDelegated);

        // Verify that the mock Converter was invoked exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, BigDecimal.class);
    }
}

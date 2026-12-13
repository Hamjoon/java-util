package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;

public class BigDecimalConversions_toDate_9_SBTest {

    @Test
    public void testToDate() {
        // ------------------------------------------------------------
        // 1) Numeric conversion – a BigDecimal should be interpreted as
        //    epoch seconds (the current implementation multiplies by 1000
        //    to obtain milliseconds) and converted directly without invoking
        //    the supplied Converter.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal numeric = new BigDecimal("12345");               // 12 345 seconds after epoch
        Date expectedNumeric = new Date(numeric.longValue() * 1000L); // Date(12345 * 1000)
        Date actualNumeric = BigDecimalConversions.toDate(numeric, mockConverter);
        assertEquals("BigDecimal should be converted to Date using its long value as seconds",
                     expectedNumeric, actualNumeric);

        // ------------------------------------------------------------
        // 2) Fallback conversion – when the source object is not a Number,
        //    the method should delegate to the provided Converter to obtain
        //    an Instant, then wrap it in a Date.
        // ------------------------------------------------------------
        String fallbackSource = "fallback";
        Instant instant = Instant.ofEpochSecond(9876L);
        Mockito.when(mockConverter.convert(fallbackSource, Instant.class)).thenReturn(instant);

        Date expectedFallback = Date.from(instant);
        Date actualFallback = BigDecimalConversions.toDate(fallbackSource, mockConverter);
        assertEquals("When source is not a Number, conversion should be delegated to the Converter",
                     expectedFallback, actualFallback);
    }
}

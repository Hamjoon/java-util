package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class BigDecimalConversions_toCalendar_1_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange ------------------------------------------------------------
        // 12.345 seconds -> 12_345 milliseconds
        BigDecimal seconds = new BigDecimal("12.345");
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // Mock the Converter hierarchy so that getOptions().getTimeZone() returns UTC.
        // Use a deep‑stubbed mock to avoid needing the concrete Options class.
        Converter mockConverter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(mockConverter.getOptions().getTimeZone()).thenReturn(utc);

        // Act ----------------------------------------------------------------
        Calendar result = BigDecimalConversions.toCalendar(seconds, mockConverter);

        // Assert -------------------------------------------------------------
        long expectedMillis = seconds.multiply(new BigDecimal(1000)).longValue();
        assertEquals("Calendar should contain the correct milliseconds value",
                expectedMillis, result.getTimeInMillis());

        assertEquals("Calendar should use the TimeZone supplied by the Converter",
                utc, result.getTimeZone());
    }
}

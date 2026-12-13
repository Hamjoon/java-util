package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BigIntegerConversions_toCalendar_6_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: a known epoch nanosecond value (2020‑09‑13T12:26:40.000Z)
        long epochMillis = 1_600_000_000_000L;
        BigInteger epochNanos = BigInteger.valueOf(epochMillis).multiply(BigInteger.valueOf(1_000_000L));

        // Mock a Converter that returns UTC as its time‑zone
        Converter converter = mock(Converter.class, RETURNS_DEEP_STUBS);
        when(converter.getOptions().getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Act: invoke the conversion
        Calendar calendar = BigIntegerConversions.toCalendar(epochNanos, converter);

        // Assert: the calendar holds the correct millisecond instant
        assertEquals("Calendar should contain the expected epoch milliseconds",
                epochMillis, calendar.getTimeInMillis());

        // Assert: the calendar uses the time‑zone supplied by the converter
        assertEquals("Calendar should use the UTC time‑zone from the converter",
                TimeZone.getTimeZone("UTC"), calendar.getTimeZone());
    }
}

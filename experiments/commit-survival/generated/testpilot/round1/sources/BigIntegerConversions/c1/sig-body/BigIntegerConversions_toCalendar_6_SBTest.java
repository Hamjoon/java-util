package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Calendar;
import java.util.TimeZone;

public class BigIntegerConversions_toCalendar_6_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: create a BigInteger representing epoch nanoseconds (1.5 seconds)
        BigInteger epochNanos = BigInteger.valueOf(1_500_000_000L); // 1.5 seconds = 1 500 ms

        // Mock the Converter and its options to return a known TimeZone (UTC)
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        TimeZone utc = TimeZone.getTimeZone("UTC");

        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(utc);

        // Act: invoke the method under test
        Calendar result = BigIntegerConversions.toCalendar(epochNanos, converter);

        // Assert: the Calendar should use the mocked TimeZone and have the correct millis value
        assertEquals("Calendar should use the UTC time zone supplied by the converter options",
                     utc, result.getTimeZone());
        assertEquals("Calendar time in millis should be epochNanos / 1_000_000",
                     1_500L, result.getTimeInMillis());
    }
}

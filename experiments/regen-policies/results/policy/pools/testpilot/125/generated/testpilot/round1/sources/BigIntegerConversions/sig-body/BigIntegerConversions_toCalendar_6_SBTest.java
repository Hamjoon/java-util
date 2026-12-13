package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Options;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Calendar;
import java.util.TimeZone;

public class BigIntegerConversions_toCalendar_6_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange ------------------------------------------------------------
        // epoch nanoseconds for 2017‑07‑14T02:40:00.000Z  (1500000000000 ms)
        BigInteger epochNanos = new BigInteger("1500000000000000000"); // 1.5e18 ns
        BigInteger expectedMillis = epochNanos.divide(BigInteger.valueOf(1_000_000L));

        // Mock the Converter hierarchy to supply a known TimeZone (UTC)
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        TimeZone utc = TimeZone.getTimeZone("UTC");

        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(utc);

        // Act ----------------------------------------------------------------
        Calendar result = BigIntegerConversions.toCalendar(epochNanos, converter);

        // Assert -------------------------------------------------------------
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar should use the supplied UTC time zone",
                utc, result.getTimeZone());
        assertEquals("Calendar time in millis must match the converted epoch millis",
                expectedMillis.longValue(), result.getTimeInMillis());
    }
}

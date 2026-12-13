package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.TimeZone;

public class BigDecimalConversions_toCalendar_1_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: a BigDecimal representing seconds and a mocked Converter that supplies a known TimeZone
        BigDecimal seconds = new BigDecimal("2.345"); // 2.345 seconds = 2345 milliseconds
        Converter converter = Mockito.mock(Converter.class);
        Converter.Options options = Mockito.mock(Converter.Options.class);
        TimeZone utc = TimeZone.getTimeZone("UTC");

        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(utc);

        // Act: invoke the method under test
        Calendar calendar = BigDecimalConversions.toCalendar(seconds, converter);

        // Assert: verify the Calendar is correctly populated
        assertNotNull("Calendar should not be null", calendar);
        assertEquals("TimeZone should be the one supplied by the converter", utc, calendar.getTimeZone());
        assertEquals("Milliseconds should equal seconds * 1000", 2345L, calendar.getTimeInMillis());

        // Verify that the converter's options were consulted
        Mockito.verify(converter).getOptions();
        Mockito.verify(options).getTimeZone();
    }
}

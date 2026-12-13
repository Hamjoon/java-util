package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.time.Year;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toYear(Object, Converter)}.
 */
public class TimestampConversions_toYear_11_STest {

    @Test
    public void testToYear() {
        // -------------------------------------------------
        // 1. Convert a java.sql.Timestamp – should NOT use the Converter
        // -------------------------------------------------
        Calendar cal = new GregorianCalendar(2021, Calendar.MARCH, 15);
        // Use java.sql.Timestamp instead of java.util.Date to match the implementation expectations
        Timestamp timestamp = new Timestamp(cal.getTimeInMillis());

        // mock Converter – we do NOT expect it to be used for Timestamp conversion
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        Year yearFromTimestamp = TimestampConversions.toYear(timestamp, mockConverter);
        assertThat(yearFromTimestamp, is(Year.of(2021)));

        // verify that the mock was never invoked for the Timestamp case
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.any());

        // -------------------------------------------------
        // 2. Convert a String – should delegate to the Converter
        // -------------------------------------------------
        String yearString = "2020";

        // configure the mock to return Year.of(2020) when asked to convert the String
        Mockito.when(mockConverter.convert(Mockito.eq(yearString), Mockito.eq(Year.class)))
               .thenReturn(Year.of(2020));

        Year yearFromString = TimestampConversions.toYear(yearString, mockConverter);
        assertThat(yearFromString, is(Year.of(2020)));

        // verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(yearString), Mockito.eq(Year.class));
    }
}

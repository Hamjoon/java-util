package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import java.time.Instant;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toCalendar(Object, Converter)}.
 */
public class InstantConversions_toCalendar_10_STest {

    @Test
    public void testToCalendar() {
        // Arrange – a known instant and a date that represent the same point in time
        long epochMillis = 1_622_548_800_123L;               // 2021‑06‑01T12:00:00.123Z
        Instant instant = Instant.ofEpochMilli(epochMillis);
        Date date = new Date(epochMillis);

        // A mock Converter – it must return a non‑null ConverterOptions with a TimeZone
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Act – convert the Instant
        Calendar calFromInstant = InstantConversions.toCalendar(instant, mockConverter);
        // Act – convert the Date
        Calendar calFromDate = InstantConversions.toCalendar(date, mockConverter);
        // Act – convert a raw long (Number)
        Calendar calFromLong = InstantConversions.toCalendar(epochMillis, mockConverter);

        // Assert – all calendars are non‑null and hold the same epoch milliseconds
        assertNotNull("Calendar from Instant must not be null", calFromInstant);
        assertNotNull("Calendar from Date must not be null", calFromDate);
        assertNotNull("Calendar from Long must not be null", calFromLong);

        assertThat(calFromInstant.getTimeInMillis(), is(epochMillis));
        assertThat(calFromDate.getTimeInMillis(), is(epochMillis));
        assertThat(calFromLong.getTimeInMillis(), is(epochMillis));

        // Verify that the mock Converter was only used to obtain its options
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}

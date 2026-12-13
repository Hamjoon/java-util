package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toCalendar(Object, Converter)}.
 */
public class LocalDateConversions_toCalendar_9_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – create a ZonedDateTime that we know the instant for
        ZonedDateTime source = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000,
                                                ZoneId.of("America/New_York"));
        long expectedMillis = source.toInstant().toEpochMilli();

        // Mock a Converter that returns a ConverterOptions with a known TimeZone (UTC)
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Act – invoke the method under test
        Calendar result = LocalDateConversions.toCalendar(source, converter);

        // Assert – Calendar should use the mocked TimeZone and the correct epoch millis
        assertNotNull("Resulting Calendar must not be null", result);
        assertEquals("Calendar should use the UTC time zone from ConverterOptions",
                     TimeZone.getTimeZone("UTC"), result.getTimeZone());
        assertEquals("Calendar should contain the same instant as the source ZonedDateTime",
                     expectedMillis, result.getTimeInMillis());

        // Additional sanity check: fields in UTC correspond to the instant
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(expectedMillis);
        assertThat(result.get(Calendar.YEAR), is(utcCal.get(Calendar.YEAR)));
        assertThat(result.get(Calendar.MONTH), is(utcCal.get(Calendar.MONTH)));
        assertThat(result.get(Calendar.DAY_OF_MONTH), is(utcCal.get(Calendar.DAY_OF_MONTH)));
        assertThat(result.get(Calendar.HOUR_OF_DAY), is(utcCal.get(Calendar.HOUR_OF_DAY)));
        assertThat(result.get(Calendar.MINUTE), is(utcCal.get(Calendar.MINUTE)));
        assertThat(result.get(Calendar.SECOND), is(utcCal.get(Calendar.SECOND)));
        assertThat(result.get(Calendar.MILLISECOND), is(utcCal.get(Calendar.MILLISECOND)));
    }
}

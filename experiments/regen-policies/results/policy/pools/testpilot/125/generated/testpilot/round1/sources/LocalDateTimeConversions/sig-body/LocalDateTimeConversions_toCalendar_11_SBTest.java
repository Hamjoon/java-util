package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateTimeConversions#toCalendar(Object, Converter)}.
 */
public class LocalDateTimeConversions_toCalendar_11_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – create a known ZonedDateTime instance
        ZonedDateTime sourceZdt = ZonedDateTime.of(
                LocalDateTime.of(2020, 1, 2, 3, 4, 5),
                ZoneId.of("America/New_York"));   // EST (UTC‑05:00)

        // Mock the Converter and its Options to return a specific TimeZone (UTC)
        Converter mockConverter = Mockito.mock(Converter.class);
        Converter.Options mockOptions = Mockito.mock(Converter.Options.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Act – invoke the method under test
        Calendar result = LocalDateTimeConversions.toCalendar(sourceZdt, mockConverter);

        // Assert – the Calendar should use the mocked TimeZone (UTC)
        assertThat(result.getTimeZone().getID(), is("UTC"));

        // The instant (epoch milli) must be identical to the source ZonedDateTime's instant
        long expectedMillis = sourceZdt.toInstant().toEpochMilli();
        assertThat(result.getTimeInMillis(), is(expectedMillis));
    }
}

package com.cedarsoftware.util.convert;

import org.junit.Test;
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

        // Mock the Converter and stub its Options to return a specific TimeZone (UTC)
        // Use deep stubs so we can chain getOptions().getTimeZone()
        Converter mockConverter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(mockConverter.getOptions().getTimeZone())
               .thenReturn(TimeZone.getTimeZone("UTC"));

        // Act – invoke the method under test
        Calendar result = LocalDateTimeConversions.toCalendar(sourceZdt, mockConverter);

        // Assert – the Calendar should use the mocked TimeZone (UTC)
        assertThat(result.getTimeZone().getID(), is("UTC"));

        // The instant (epoch milli) must be identical to the source ZonedDateTime's instant
        long expectedMillis = sourceZdt.toInstant().toEpochMilli();
        assertThat(result.getTimeInMillis(), is(expectedMillis));
    }
}

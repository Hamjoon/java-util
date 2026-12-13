package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CalendarConversions#create(long, Converter)}.
 */
public class CalendarConversions_create_16_SBTest {

    @Test
    public void testCreate() {
        // Arrange
        long epochMilli = 1622548800123L; // 2021-06-01T12:00:00.123Z
        TimeZone expectedTimeZone = TimeZone.getTimeZone("America/Los_Angeles");

        // Use a deep‑stubbed mock so we can stub getOptions().getTimeZone()
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getTimeZone()).thenReturn(expectedTimeZone);

        // Act
        Calendar result = CalendarConversions.create(epochMilli, converter);

        // Assert – the calendar should use the converter's time‑zone
        assertThat(result.getTimeZone(), is(expectedTimeZone));

        // The calendar should represent the exact instant supplied
        assertThat(result.getTimeInMillis(), is(epochMilli));

        // Because CalendarConversions clears the calendar before setting the time,
        // fields that are not part of the instant should be in their default (cleared) state.
        // For example, the AM_PM field should be 0 (AM) after a clear+set.
        assertThat(result.isSet(Calendar.AM_PM), is(false));
    }
}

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

        // After CalendarConversions creates the calendar it sets the time, which
        // causes the AM_PM field to be set (value 0 for AM).  Therefore we expect
        // the field to be marked as set.
        assertThat(result.isSet(Calendar.AM_PM), is(true));
        // Additionally, verify that the value corresponds to AM (0)
        assertThat(result.get(Calendar.AM_PM), is(Calendar.AM));
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;               // <-- added import
import java.time.LocalTime;
import java.util.Calendar;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@code LocalTimeConversions.toCalendar(Object, Converter)} method.
 */
public class LocalTimeConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange ------------------------------------------------------------
        // a LocalTime with hour, minute, second and a non‑zero nanosecond part
        LocalTime localTime = LocalTime.of(13, 45, 30, 123_456_789); // 123 ms + 456 µs + 789 ns

        // Mock the Options object that supplies the TimeZone
        Options mockOptions = Mockito.mock(Options.class);
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Mockito.when(mockOptions.getTimeZone()).thenReturn(utc);

        // Mock the Converter to return the mocked Options
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act ----------------------------------------------------------------
        Calendar result = LocalTimeConversions.toCalendar(localTime, mockConverter);

        // Assert -------------------------------------------------------------
        // Verify the Calendar uses the TimeZone supplied by the Converter
        assertThat(result.getTimeZone(), is(sameInstance(utc)));

        // Verify hour, minute, second and millisecond fields are correctly set
        assertThat(result.get(Calendar.HOUR_OF_DAY), is(localTime.getHour()));
        assertThat(result.get(Calendar.MINUTE), is(localTime.getMinute()));
        assertThat(result.get(Calendar.SECOND), is(localTime.getSecond()));
        // nanoseconds -> milliseconds (truncates the remainder)
        int expectedMillis = localTime.getNano() / 1_000_000;
        assertThat(result.get(Calendar.MILLISECOND), is(expectedMillis));

        // The date part (year, month, day) should be "today" in the supplied zone.
        Calendar now = Calendar.getInstance(utc);
        assertThat(result.get(Calendar.YEAR), is(now.get(Calendar.YEAR)));
        assertThat(result.get(Calendar.MONTH), is(now.get(Calendar.MONTH)));
        assertThat(result.get(Calendar.DAY_OF_MONTH), is(now.get(Calendar.DAY_OF_MONTH)));
    }
}

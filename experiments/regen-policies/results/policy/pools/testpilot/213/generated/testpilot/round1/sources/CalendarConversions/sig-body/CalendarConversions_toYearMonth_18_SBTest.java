package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CalendarConversions#toYearMonth(Object, Converter)}.
 */
public class CalendarConversions_toYearMonth_18_SBTest {

    @Test
    public void testToYearMonth() {
        // Create a Calendar set to 2023‑01‑01 01:00:00 UTC
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.set(2023, Calendar.JANUARY, 1, 1, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // Mock Options to return a non‑UTC zone (America/New_York = UTC‑5)
        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        // Mock Converter to return the mocked Options
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Perform the conversion
        YearMonth result = CalendarConversions.toYearMonth(calendar, mockConverter);

        // 2023‑01‑01 01:00 UTC is 2022‑12‑31 20:00 in America/New_York,
        // therefore the expected YearMonth is 2022‑12.
        YearMonth expected = YearMonth.of(2022, 12);

        assertThat("The converted YearMonth should reflect the target zone offset",
                result, is(equalTo(expected)));
    }
}

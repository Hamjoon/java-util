package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.YearMonth;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CalendarConversions#toYearMonth(Object, Converter)}.
 */
public class CalendarConversions_toYearMonth_18_SBTest {

    @Test
    public void testToYearMonth() {
        // Preserve the original default time‑zone so we can restore it after the test
        TimeZone originalDefault = TimeZone.getDefault();
        try {
            // Set the JVM default zone to a non‑UTC zone (America/New_York = UTC‑5)
            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"));

            // Create a Calendar set to 2023‑01‑01 01:00:00 UTC
            Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
            calendar.set(2023, Calendar.JANUARY, 1, 1, 0, 0);
            calendar.set(Calendar.MILLISECOND, 0);

            // Mock a Converter – we do not need any Options object for this test
            Converter mockConverter = Mockito.mock(Converter.class);
            Mockito.when(mockConverter.getOptions()).thenReturn(null); // forces use of default zone

            // Perform the conversion
            YearMonth result = CalendarConversions.toYearMonth(calendar, mockConverter);

            // 2023‑01‑01 01:00 UTC is 2022‑12‑31 20:00 in America/New_York,
            // therefore the expected YearMonth is 2022‑12.
            YearMonth expected = YearMonth.of(2022, 12);

            assertThat("The converted YearMonth should reflect the target zone offset",
                    result, is(equalTo(expected)));
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalDefault);
        }
    }
}

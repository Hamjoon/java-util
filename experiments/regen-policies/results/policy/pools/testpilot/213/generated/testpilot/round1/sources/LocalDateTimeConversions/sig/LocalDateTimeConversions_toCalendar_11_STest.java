package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateTimeConversions#toCalendar(Object, Converter)}.
 */
public class LocalDateTimeConversions_toCalendar_11_STest {

    @Test
    public void testToCalendar() {
        // Fix the default time‑zone to UTC so the test is deterministic
        TimeZone originalTz = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Arrange – a known LocalDateTime and the Date it should become
            LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 13, 45, 30, 123_000_000); // 123 ms
            Date expectedDate = Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());

            // Mock a Converter that will be called by toCalendar
            Converter converter = Mockito.mock(Converter.class);
            Mockito.when(converter.convert(ldt, Date.class)).thenReturn(expectedDate);

            // Act – invoke the method under test
            Calendar result = LocalDateTimeConversions.toCalendar(ldt, converter);

            // Assert – the Calendar should contain the same instant as the expected Date
            assertNotNull("Resulting Calendar must not be null", result);
            assertEquals("Calendar time (ms) must match expected Date", expectedDate.getTime(), result.getTimeInMillis());

            // Verify that the Calendar fields correspond to the original LocalDateTime
            assertEquals(2023, result.get(Calendar.YEAR));
            assertEquals(Calendar.MAY, result.get(Calendar.MONTH)); // months are zero‑based in Calendar
            assertEquals(15, result.get(Calendar.DAY_OF_MONTH));
            assertEquals(13, result.get(Calendar.HOUR_OF_DAY));
            assertEquals(45, result.get(Calendar.MINUTE));
            assertEquals(30, result.get(Calendar.SECOND));
            // Milliseconds are derived from the nanosecond part (123_000_000 ns = 123 ms)
            assertEquals(123, result.get(Calendar.MILLISECOND));

            // Verify that the mock Converter was used exactly once with the expected arguments
            Mockito.verify(converter, Mockito.times(1)).convert(ldt, Date.class);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalTz);
        }
    }
}

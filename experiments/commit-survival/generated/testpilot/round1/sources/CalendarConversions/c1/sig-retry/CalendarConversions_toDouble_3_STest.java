package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toDouble(Object, Converter)}.
 *
 * The {@code CalendarConversions.toDouble} implementation returns the epoch time
 * in **seconds** (as a {@code double}), not milliseconds. The test therefore
 * asserts against the expected seconds value.
 */
public class CalendarConversions_toDouble_3_STest {

    @Test
    public void testToDouble() {
        // Arrange: create a Calendar set to a known instant (UTC) so the epoch seconds are deterministic.
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expectedMillis = cal.getTimeInMillis();

        // CalendarConversions.toDouble returns seconds, so convert the expected value.
        double expectedSeconds = expectedMillis / 1000.0;

        // Act: invoke the conversion method. No Converter is required for Calendar → double.
        double actual = CalendarConversions.toDouble(cal, (Converter) null);

        // Assert: the double result must equal the calendar's epoch seconds.
        assertEquals("Calendar should be converted to its epoch seconds as a double",
                expectedSeconds, actual, 0.0);
    }
}

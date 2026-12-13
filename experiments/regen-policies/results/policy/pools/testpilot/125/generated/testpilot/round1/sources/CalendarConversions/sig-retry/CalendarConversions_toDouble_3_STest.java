package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toDouble(Object, Converter)}.
 */
public class CalendarConversions_toDouble_3_STest {

    @Test
    public void testToDouble() {
        // Arrange – a known instant (2020‑01‑01T00:00:00.000Z)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.clear();                     // clear all fields
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        long expectedMillis = cal.getTimeInMillis();

        // CalendarConversions.toDouble returns epoch seconds as a double,
        // so we need to convert the expected milliseconds to seconds.
        double expectedDouble = expectedMillis / 1000.0;

        // A mock Converter – CalendarConversions does not use it for Calendar → double,
        // but the signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        double actual = CalendarConversions.toDouble(cal, mockConverter);

        // Assert – the double value must equal the epoch‑seconds as double
        assertEquals("Calendar should be converted to its epoch‑seconds as double",
                     expectedDouble, actual, 0.0);

        // Additional sanity check: passing null should return 0.0 (as per library contract).
        double nullResult = CalendarConversions.toDouble(null, mockConverter);
        assertEquals("Null input should be converted to 0.0", 0.0, nullResult, 0.0);
    }
}

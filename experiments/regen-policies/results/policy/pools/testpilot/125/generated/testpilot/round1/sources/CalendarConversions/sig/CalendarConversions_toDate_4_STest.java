package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link CalendarConversions#toDate(Object, Converter)}.
 */
public class CalendarConversions_toDate_4_STest {

    @Test
    public void testToDate() {
        // ------------------------------------------------------------
        // Arrange – a known instant expressed as a Calendar and as epoch ms
        // ------------------------------------------------------------
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0);
        Date expected = cal.getTime();

        // ------------------------------------------------------------
        // A mock Converter – the conversion logic for Calendar/Long does
        // not delegate to the Converter, so we verify it is never used.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        // ------------------------------------------------------------
        // Act & Assert – conversion from Calendar
        // ------------------------------------------------------------
        Date fromCalendar = CalendarConversions.toDate(cal, mockConverter);
        assertEquals("Conversion from Calendar should preserve the instant", expected, fromCalendar);

        // ------------------------------------------------------------
        // Act & Assert – conversion from Long (epoch milliseconds)
        // ------------------------------------------------------------
        Long epoch = expected.getTime();
        Date fromLong = CalendarConversions.toDate(epoch, mockConverter);
        assertEquals("Conversion from Long epoch millis should preserve the instant", expected, fromLong);

        // ------------------------------------------------------------
        // Act & Assert – conversion of null returns null
        // ------------------------------------------------------------
        assertNull("Conversion of null should return null", CalendarConversions.toDate(null, mockConverter));

        // ------------------------------------------------------------
        // Verify – the mock Converter was never invoked
        // ------------------------------------------------------------
        Mockito.verifyZeroInteractions(mockConverter);
    }
}

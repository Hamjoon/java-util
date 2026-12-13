package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Calendar;

/**
 * Tests for {@link StringConversions#toCalendar(Object, Converter)}.
 */
public class StringConversions_toCalendar_28_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – a real Converter instance (the library’s default conversion engine)
        Converter converter = new Converter(new ConverterOptions());

        // Act – convert a well‑formed ISO‑8601 UTC timestamp
        Calendar cal = StringConversions.toCalendar("2023-05-01T12:34:56Z", converter);

        // Assert – the Calendar reflects the same instant in UTC
        assertNotNull("Calendar should not be null", cal);
        assertEquals(2023, cal.get(Calendar.YEAR));
        assertEquals(Calendar.MAY, cal.get(Calendar.MONTH));          // months are zero‑based
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(12, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(34, cal.get(Calendar.MINUTE));
        assertEquals(56, cal.get(Calendar.SECOND));

        // Act & Assert – a year less than 2 must cause an IllegalArgumentException
        try {
            StringConversions.toCalendar("0001-01-01T00:00:00Z", converter);
            fail("Expected IllegalArgumentException for year < 2");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("year less than 2"));
        }
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Date;

/**
 * Tests for {@link CalendarConversions#toDate(Object, Converter)}.
 */
public class CalendarConversions_toDate_6_SBTest {

    @Test
    public void testToDate() {
        // Arrange: a known Calendar instance
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 15, 10, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date expected = cal.getTime();

        // A mock Converter – the method does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Calendar to a Date
        Date actual = CalendarConversions.toDate(cal, mockConverter);

        // Assert: the returned Date matches the Calendar's time
        assertEquals("The converted Date should match the Calendar's time", expected, actual);

        // Additional scenario: passing a non‑Calendar should result in a ClassCastException
        Object notACalendar = new Object();
        try {
            CalendarConversions.toDate(notACalendar, mockConverter);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
            assertThat(e.getMessage(), Matchers.containsString("java.util.Calendar"));
        }
    }
}

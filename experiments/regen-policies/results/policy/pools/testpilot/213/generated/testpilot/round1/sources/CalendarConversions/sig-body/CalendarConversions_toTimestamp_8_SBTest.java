package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * Tests for {@link CalendarConversions#toTimestamp(Object, Converter)}.
 */
public class CalendarConversions_toTimestamp_8_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange – create a Calendar set to a known instant
        Calendar cal = new GregorianCalendar();
        cal.set(2023, Calendar.MARCH, 15, 12, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        long expectedMillis = cal.getTimeInMillis();

        // A mock Converter is supplied even though the method does not use it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Calendar to a Timestamp
        Timestamp ts = CalendarConversions.toTimestamp(cal, mockConverter);

        // Assert – the Timestamp should represent the same instant as the Calendar
        assertNotNull("Timestamp should not be null", ts);
        assertEquals("Timestamp millis should match Calendar millis", expectedMillis, ts.getTime());

        // Additional sanity checks using Hamcrest
        assertThat(ts, Matchers.instanceOf(Timestamp.class));
        assertThat(ts.getTime(), Matchers.equalTo(expectedMillis));

        // Verify that passing a non‑Calendar object results in a ClassCastException
        try {
            CalendarConversions.toTimestamp("not a calendar", mockConverter);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected path – nothing to do
        }

        // Verify that passing a null Calendar throws a NullPointerException
        try {
            CalendarConversions.toTimestamp(null, mockConverter);
            fail("Expected NullPointerException when passing null as the Calendar");
        } catch (NullPointerException e) {
            // Expected path – nothing to do
        }
    }
}

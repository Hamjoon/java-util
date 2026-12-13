package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toInstant(Object, Converter)}.
 */
public class CalendarConversions_toInstant_8_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: a known calendar instance (UTC) representing a fixed instant
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.set(2020, Calendar.JANUARY, 1, 12, 34, 56);
        calendar.set(Calendar.MILLISECOND, 789);
        long expectedMillis = calendar.getTimeInMillis();
        Instant expectedInstant = Instant.ofEpochMilli(expectedMillis);

        // A mock Converter – the method under test does not use it, but we must supply one
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        Instant actualInstant = CalendarConversions.toInstant(calendar, mockConverter);

        // Assert: the returned Instant matches the calendar's instant
        assertThat(actualInstant, is(equalTo(expectedInstant)));

        // -----------------------------------------------------------------
        // Additional check: passing a non‑Calendar object should result in
        // a ClassCastException (the method casts without validation).
        // -----------------------------------------------------------------
        Object notACalendar = "I am not a calendar";
        try {
            CalendarConversions.toInstant(notACalendar, mockConverter);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected path – verify the message mentions Calendar
            assertThat(e.getMessage(), containsString("java.util.Calendar"));
        }
    }
}

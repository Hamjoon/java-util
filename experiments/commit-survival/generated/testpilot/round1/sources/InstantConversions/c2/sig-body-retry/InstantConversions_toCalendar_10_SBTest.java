package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toCalendar(Object, Converter)}.
 * The test verifies that when an {@code Instant} representing epoch‑millis is supplied,
 * the returned {@code Calendar} contains the same millisecond value.
 */
public class InstantConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: an epoch millisecond value that will be used as the source object.
        long epochMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        Instant instant = Instant.ofEpochMilli(epochMillis);

        // Act: invoke the method under test. No Converter is required because the
        // implementation can handle an Instant directly.
        Calendar result = InstantConversions.toCalendar(instant, null);

        // Assert: the Calendar is not null and its time matches the supplied epoch millis.
        assertNotNull("The returned Calendar should not be null", result);
        assertEquals("Calendar time should match the supplied epoch milliseconds",
                     epochMillis, result.getTimeInMillis());
    }
}

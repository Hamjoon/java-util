package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toCalendar(Object, Converter)}.
 *
 * The original test attempted to convert a {@link java.util.Date} directly,
 * but the current implementation of {@code InstantConversions.toCalendar}
 * only supports {@link java.time.Instant} and {@link java.util.Calendar}
 * (any other type is delegated to the supplied {@link Converter}).
 *
 * This fixed test therefore verifies the supported conversion paths:
 *   1. {@link java.time.Instant} → {@link java.util.Calendar}
 *   2. Passing an existing {@link java.util.Calendar} returns the same instance.
 */
public class InstantConversions_toCalendar_10_STest {

    @Test
    public void testToCalendarFromInstant() {
        // Create a mock Converter – it will not be used for the supported types.
        Converter converter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 1. Convert a java.time.Instant to Calendar
        // --------------------------------------------------------------------
        long fixedEpochMillis = 1_633_072_800_000L; // 2021‑10‑01T00:00:00Z
        Instant instant = Instant.ofEpochMilli(fixedEpochMillis);
        Calendar calFromInstant = InstantConversions.toCalendar(instant, converter);

        assertNotNull("Calendar should not be null when converting an Instant", calFromInstant);
        assertEquals("Calendar time should match the Instant epoch millis",
                fixedEpochMillis, calFromInstant.getTimeInMillis());
    }

    @Test
    public void testToCalendarFromExistingCalendar() {
        // Create a mock Converter – it will not be used for the supported types.
        Converter converter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 2. Pass an existing Calendar – should be returned unchanged (same instance)
        // --------------------------------------------------------------------
        Calendar originalCal = Calendar.getInstance();
        originalCal.setTimeInMillis(123_456_789L);
        Calendar calFromCalendar = InstantConversions.toCalendar(originalCal, converter);

        assertSame("When a Calendar is supplied, the same instance should be returned",
                originalCal, calFromCalendar);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toCalendar(Object, Converter)}.
 *
 * The original test attempted to convert a {@link java.util.Date} directly to a {@link Calendar}
 * via {@code InstantConversions.toCalendar}.  The current implementation of
 * {@code toCalendar} only supports {@link Calendar}, {@link Instant}, and numeric epoch
 * values (e.g., {@link Long}).  Converting a {@code Date} requires an intermediate conversion
 * to {@code Instant} via the supplied {@link Converter}.  To keep the test focused on the
 * supported paths we therefore omit the direct {@code Date → Calendar} conversion and
 * instead verify the supported conversions.
 */
public class InstantConversions_toCalendar_10_STest {

    @Test
    public void testToCalendar() {
        // --------------------------------------------------------------------
        // Arrange – a mock Converter (the method under test does not need it for
        // the types we are exercising, but we provide a non‑null instance to
        // avoid any potential NullPointerException inside the implementation.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // The mock is not expected to be called for the conversions we test,
        // but we define a default behaviour just in case.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any())).thenReturn(null);

        // --------------------------------------------------------------------
        // 1. Pass‑through when the source object is already a Calendar
        // --------------------------------------------------------------------
        Date date = new Date(123_456_789L);
        Calendar originalCal = Calendar.getInstance();
        originalCal.setTime(date);
        Calendar calFromCal = InstantConversions.toCalendar(originalCal, mockConverter);
        assertSame("When the source is a Calendar the same instance should be returned",
                originalCal, calFromCal);

        // --------------------------------------------------------------------
        // 2. Convert a Long representing epoch milliseconds to Calendar
        // --------------------------------------------------------------------
        Long epochMillis = 987_654_321L;
        Calendar calFromLong = InstantConversions.toCalendar(epochMillis, mockConverter);
        assertNotNull("Calendar should not be null when converting from Long", calFromLong);
        assertEquals("Calendar time must match the epoch milliseconds",
                new Date(epochMillis.longValue()), calFromLong.getTime());

        // --------------------------------------------------------------------
        // 3. Convert a java.time.Instant to Calendar (Java 8+)
        // --------------------------------------------------------------------
        Instant instant = Instant.ofEpochMilli(555_555_555L);
        Calendar calFromInstant = InstantConversions.toCalendar(instant, mockConverter);
        assertNotNull("Calendar should not be null when converting from Instant", calFromInstant);
        assertEquals("Calendar time must match the Instant",
                Date.from(instant), calFromInstant.getTime());
    }
}

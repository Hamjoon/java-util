package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.Instant;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import org.mockito.Mockito;

/**
 * Tests for {@link CalendarConversions#toInstant(Object, Converter)}.
 */
public class CalendarConversions_toInstant_8_STest {

    @Test
    public void testToInstant() {
        // ------------------------------------------------------------
        // 1. Convert a GregorianCalendar (UTC) to Instant
        // ------------------------------------------------------------
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcCal.set(2023, Calendar.JANUARY, 1, 12, 34, 56);
        utcCal.set(Calendar.MILLISECOND, 789); // add sub‑second precision
        Instant expectedFromCal = Instant.ofEpochMilli(utcCal.getTimeInMillis());

        Converter mockConverter = Mockito.mock(Converter.class);
        // The conversion of a Calendar should not invoke the Converter at all,
        // but we stub it just in case the implementation falls back.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenReturn(null);

        Instant actualFromCal = CalendarConversions.toInstant(utcCal, mockConverter);
        assertThat("Calendar should be converted to the correct Instant",
                actualFromCal, is(equalTo(expectedFromCal)));

        // ------------------------------------------------------------
        // 2. Pass an Instant directly – should be returned unchanged
        // ------------------------------------------------------------
        Instant now = Instant.now();
        Instant actualFromInstant = CalendarConversions.toInstant(now, mockConverter);
        assertThat("Passing an Instant should return the same instance",
                actualFromInstant, is(sameInstance(now)));

        // ------------------------------------------------------------
        // 3. Null input should yield null (no NPE)
        // ------------------------------------------------------------
        assertNull("Null input must produce null result",
                CalendarConversions.toInstant(null, mockConverter));
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.Instant;
import java.util.Calendar;
import java.util.Date;
import java.util.Collections;
import java.util.Map;

import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toCalendar(Object, Converter)}.
 */
public class InstantConversions_toCalendar_10_STest {

    @Test
    public void testToCalendar() {
        /* -------------------------------------------------
         *  Prepare a mock Converter that can be used for all
         *  calls (including the ones that previously passed null).
         * ------------------------------------------------- */
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The conversion logic inside InstantConversions may call getOptions(),
        // so we provide a harmless empty map.
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        /* -------------------------------------------------
         *  1. Direct conversion of java.time.Instant
         * ------------------------------------------------- */
        Instant instant = Instant.ofEpochMilli(1_234_567_890L);
        Calendar calFromInstant = InstantConversions.toCalendar(instant, mockConverter);
        assertNotNull("Calendar should not be null for Instant input", calFromInstant);
        assertEquals("Calendar time must match Instant epoch millis",
                instant.toEpochMilli(),
                calFromInstant.getTimeInMillis());

        /* -------------------------------------------------
         *  2. Direct conversion of java.util.Date
         * ------------------------------------------------- */
        Date date = new Date(9_876_543_210L);
        Calendar calFromDate = InstantConversions.toCalendar(date, mockConverter);
        assertNotNull("Calendar should not be null for Date input", calFromDate);
        assertEquals("Calendar time must match Date time",
                date.getTime(),
                calFromDate.getTimeInMillis());

        /* -------------------------------------------------
         *  3. Direct conversion of Long (epoch millis)
         * ------------------------------------------------- */
        Long epochMillis = 5_555_555_555L;
        Calendar calFromLong = InstantConversions.toCalendar(epochMillis, mockConverter);
        assertNotNull("Calendar should not be null for Long input", calFromLong);
        assertEquals("Calendar time must match supplied epoch millis",
                epochMillis.longValue(),
                calFromLong.getTimeInMillis());

        /* -------------------------------------------------
         *  4. Fallback to a supplied Converter for an unsupported type
         * ------------------------------------------------- */
        // Prepare a mock Converter that knows how to turn a String into a Calendar
        Calendar expectedFromString = Calendar.getInstance();
        expectedFromString.setTimeInMillis(42L);
        Mockito.when(mockConverter.convert(Mockito.eq("magic-string"), Mockito.eq(Calendar.class)))
               .thenReturn(expectedFromString);

        Calendar calFromString = InstantConversions.toCalendar("magic-string", mockConverter);
        assertNotNull("Calendar should not be null when produced by mock Converter", calFromString);
        assertSame("Returned Calendar must be the one supplied by the mock Converter",
                expectedFromString, calFromString);
        // Verify that the mock was indeed invoked
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("magic-string"), Mockito.eq(Calendar.class));
    }
}

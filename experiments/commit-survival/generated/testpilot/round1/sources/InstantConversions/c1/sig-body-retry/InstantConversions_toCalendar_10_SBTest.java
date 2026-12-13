package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Calendar;

/**
 * Tests for {@link InstantConversions#toCalendar(Object, Converter)}.
 */
public class InstantConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – create an Instant and the expected epoch‑millis value
        Instant instant = Instant.now();
        long expectedMillis = instant.toEpochMilli();

        // Mock a Converter that knows how to turn the Instant into a Long
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // Note: Converter.convert(source, targetClass)
        Mockito.when(mockConverter.convert(Mockito.eq(instant), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        // Act – invoke the method under test
        Calendar calendar = InstantConversions.toCalendar(instant, mockConverter);

        // Assert – the Calendar should not be null and must contain the correct time
        assertNotNull("Calendar should not be null", calendar);
        assertEquals("Calendar time should match the Instant epoch millis",
                     expectedMillis, calendar.getTimeInMillis());

        // Additional sanity check: the same mock should also work for a raw Long input
        Long rawMillis = expectedMillis;
        Mockito.when(mockConverter.convert(Mockito.eq(rawMillis), Mockito.eq(Long.class)))
               .thenReturn(rawMillis);
        Calendar calendarFromLong = InstantConversions.toCalendar(rawMillis, mockConverter);
        assertNotNull("Calendar from Long should not be null", calendarFromLong);
        assertEquals("Calendar from Long should have the same time",
                     expectedMillis, calendarFromLong.getTimeInMillis());
    }
}

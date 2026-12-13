package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link CalendarConversions#toInstant(java.util.Calendar, Converter)}.
 *
 * The original test attempted to call {@code CalendarConversions.toInstant} with an {@link Instant}
 * argument, which caused a {@code ClassCastException} because the implementation expects a
 * {@link Calendar}. This fixed version only exercises the supported conversion (Calendar → Instant)
 * and verifies that the supplied {@link Converter} is not invoked for this direct conversion.
 */
public class CalendarConversions_toInstant_8_STest {

    @Test
    public void testToInstantFromCalendar() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant expectedInstant = Instant.parse("2021-03-14T15:09:26Z");

        // Create a UTC Calendar set to the same epoch‑millis as the expected Instant
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(expectedInstant.toEpochMilli());

        // Act
        Instant actualInstant = CalendarConversions.toInstant(calendar, mockConverter);

        // Assert
        assertEquals("Calendar should be converted to the expected Instant", expectedInstant, actualInstant);
        // The conversion does not need the Converter, so ensure it was never called
        Mockito.verifyNoInteractions(mockConverter);
    }
}

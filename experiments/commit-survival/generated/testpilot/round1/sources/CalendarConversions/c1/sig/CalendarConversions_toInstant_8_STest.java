package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;

public class CalendarConversions_toInstant_8_STest {

    @Test
    public void testToInstant() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant expectedInstant = Instant.parse("2021-03-14T15:09:26Z");

        // Calendar (UTC) should be converted to the same instant
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(expectedInstant.toEpochMilli());

        // Act
        Instant fromCalendar = CalendarConversions.toInstant(calendar, mockConverter);
        Instant fromInstant   = CalendarConversions.toInstant(expectedInstant, mockConverter);

        // Assert
        assertEquals("Calendar should convert to the expected Instant", expectedInstant, fromCalendar);
        assertEquals("Instant should be returned unchanged", expectedInstant, fromInstant);
    }
}

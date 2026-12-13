package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * Tests for {@link CalendarConversions#toLocalDateTime(Object, Converter)}.
 */
public class CalendarConversions_toLocalDateTime_9_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – create a mock Converter that will be asked to convert the source Calendar
        // to a ZonedDateTime. We return a known ZonedDateTime so we can verify the
        // resulting LocalDateTime.
        Converter mockConverter = mock(Converter.class);

        // The source must be a Calendar, otherwise CalendarConversions will try to cast it
        // and throw a ClassCastException (the original failure).
        ZonedDateTime expectedZoned = ZonedDateTime.of(
                2023, 5, 10,      // year, month, day
                15, 30, 45, 0,    // hour, minute, second, nano
                ZoneId.of("UTC")  // zone
        );
        Calendar sourceCalendar = GregorianCalendar.from(expectedZoned);

        // Stub the converter: when asked to convert the source Calendar to ZonedDateTime,
        // return the above ZonedDateTime.
        when(mockConverter.convert(sourceCalendar, ZonedDateTime.class)).thenReturn(expectedZoned);

        // Act – invoke the method under test.
        LocalDateTime result = CalendarConversions.toLocalDateTime(sourceCalendar, mockConverter);

        // Assert – the result should be the LocalDateTime part of the ZonedDateTime we supplied.
        LocalDateTime expectedLocal = expectedZoned.toLocalDateTime();
        assertEquals(
                "The LocalDateTime returned by toLocalDateTime should match the ZonedDateTime's local part",
                expectedLocal,
                result
        );

        // Verify that the converter was called exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(sourceCalendar, ZonedDateTime.class);
        verifyNoMoreInteractions(mockConverter);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toLocalDate(Object, Converter)}.
 */
public class CalendarConversions_toLocalDate_10_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – a mock Converter that always returns the same ZonedDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 5, 15, 10, 20, 30, 0, ZoneId.of("UTC"));
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Create a Calendar instance that will be passed to the method under test.
        // The actual calendar fields are irrelevant because the mock converter ignores them,
        // but we must supply a Calendar to avoid a ClassCastException inside the method.
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTime(Date.from(expectedZdt.toInstant()));

        // Act – invoke the method under test
        LocalDate result = CalendarConversions.toLocalDate(calendar, mockConverter);

        // Assert – the LocalDate part of the ZonedDateTime is returned
        assertEquals(LocalDate.of(2023, 5, 15), result);

        // Verify that the converter was called exactly once with the supplied Calendar and ZonedDateTime.class
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(calendar, ZonedDateTime.class);
    }
}

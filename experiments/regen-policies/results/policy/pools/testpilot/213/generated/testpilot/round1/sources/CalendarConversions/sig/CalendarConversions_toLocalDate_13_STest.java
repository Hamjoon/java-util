package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toLocalDate(Object, Converter)}.
 */
public class CalendarConversions_toLocalDate_13_STest {

    @Test
    public void testToLocalDate() {
        // Arrange – a Calendar instance representing 2023‑05‑15 in UTC
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.MAY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);

        // A mock Converter – CalendarConversions does not use it for the tested paths,
        // but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Calendar to a LocalDate
        LocalDate fromCalendar = CalendarConversions.toLocalDate(cal, mockConverter);

        // Assert – the date part is preserved, time‑zone does not affect the LocalDate
        assertEquals(LocalDate.of(2023, 5, 15), fromCalendar);

        // Act – pass a LocalDate directly (should be returned unchanged)
        LocalDate original = LocalDate.of(2022, 12, 31);
        LocalDate fromLocalDate = CalendarConversions.toLocalDate(original, mockConverter);

        // Assert – the same instance is returned
        assertSame(original, fromLocalDate);

        // Act – pass a null source
        LocalDate fromNull = CalendarConversions.toLocalDate(null, mockConverter);

        // Assert – null input yields null output
        assertNull(fromNull);
    }
}

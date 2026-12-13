package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.YearMonth;
import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * Tests for {@link CalendarConversions#toYearMonth(Object, Converter)}.
 */
public class CalendarConversions_toYearMonth_18_STest {

    @Test
    public void testToYearMonth() {
        // ----- 1. Convert a java.util.Calendar instance -----
        // Calendar months are zero‑based (JANUARY = 0).  We want March 2023.
        Calendar cal = new GregorianCalendar(2023, Calendar.MARCH, 15);
        // The Converter argument is not used for Calendar → YearMonth conversion,
        // but we still provide a non‑null value to satisfy the method signature.
        Converter dummyConverter = null;
        YearMonth fromCal = CalendarConversions.toYearMonth(cal, dummyConverter);
        YearMonth expectedCal = YearMonth.of(2023, 3);
        assertEquals("Calendar should be converted to the correct YearMonth", expectedCal, fromCal);

        // ----- 2. Pass a YearMonth directly (should be returned unchanged) -----
        YearMonth original = YearMonth.of(2021, 12);
        YearMonth fromYm = CalendarConversions.toYearMonth(original, dummyConverter);
        assertSame("When a YearMonth is supplied it should be returned unchanged", original, fromYm);
    }
}

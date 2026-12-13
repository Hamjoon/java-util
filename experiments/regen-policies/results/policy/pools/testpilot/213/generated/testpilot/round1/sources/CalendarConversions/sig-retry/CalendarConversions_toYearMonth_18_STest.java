package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.YearMonth;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link CalendarConversions#toYearMonth(Object, Converter)}.
 */
public class CalendarConversions_toYearMonth_18_STest {

    /**
     * Minimal stub implementation of {@link Converter} that satisfies the
     * requirements of {@link CalendarConversions#toYearMonth(Object, Converter)}.
     * All conversion methods simply return {@code null} and the options map is
     * an empty, immutable map.  This is sufficient because the method under
     * test only calls {@code converter.getOptions()} and never performs an
     * actual conversion.
     */
    private static class DummyConverter implements Converter {
        @Override
        public <T> T convert(Object source, Class<T> target) {
            return null;
        }

        @Override
        public <T> T convert(Object source, Class<T> target, Map<String, Object> options) {
            return null;
        }

        @Override
        public Map<String, Object> getOptions() {
            return Collections.emptyMap();
        }

        @Override
        public void setOptions(Map<String, Object> options) {
            // no‑op
        }

        @Override
        public boolean isStrict() {
            return false;
        }

        @Override
        public void setStrict(boolean strict) {
            // no‑op
        }
    }

    @Test
    public void testToYearMonth() {
        // ----- 1. Convert a java.util.Calendar instance -----
        // Calendar months are zero‑based (JANUARY = 0).  We want March 2023.
        Calendar cal = new GregorianCalendar(2023, Calendar.MARCH, 15);
        // Provide a non‑null Converter (our dummy implementation) to avoid NPE.
        Converter dummyConverter = new DummyConverter();
        YearMonth fromCal = CalendarConversions.toYearMonth(cal, dummyConverter);
        YearMonth expectedCal = YearMonth.of(2023, 3);
        assertEquals("Calendar should be converted to the correct YearMonth", expectedCal, fromCal);

        // ----- 2. Pass a YearMonth directly (should be returned unchanged) -----
        YearMonth original = YearMonth.of(2021, 12);
        YearMonth fromYm = CalendarConversions.toYearMonth(original, dummyConverter);
        assertSame("When a YearMonth is supplied it should be returned unchanged", original, fromYm);
    }
}

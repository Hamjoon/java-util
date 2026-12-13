package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link LocalDateTimeConversions#toCalendar(Object, Converter)}.
 */
public class LocalDateTimeConversions_toCalendar_11_STest {

    /**
     * Minimal {@link Converter} implementation that supplies an empty options map.
     * The {@code toCalendar} method only needs {@code getOptions()}, so other
     * methods are left with their default implementations (or will throw
     * {@link UnsupportedOperationException} if invoked).
     */
    private static final Converter DUMMY_CONVERTER = new Converter() {
        @Override
        public Map<String, Object> getOptions() {
            return Collections.emptyMap();
        }
    };

    @Test
    public void testToCalendar() {
        // ----- Scenario 1: Convert a LocalDateTime to a Calendar -----
        LocalDateTime ldt = LocalDateTime.of(2021, 3, 14, 15, 9, 26, 123_456_789);
        Calendar calFromLdt = LocalDateTimeConversions.toCalendar(ldt, DUMMY_CONVERTER);
        assertNotNull("Conversion should not return null", calFromLdt);
        assertEquals(2021, calFromLdt.get(Calendar.YEAR));
        assertEquals(Calendar.MARCH, calFromLdt.get(Calendar.MONTH)); // months are zero‑based
        assertEquals(14, calFromLdt.get(Calendar.DAY_OF_MONTH));
        assertEquals(15, calFromLdt.get(Calendar.HOUR_OF_DAY));
        assertEquals(9, calFromLdt.get(Calendar.MINUTE));
        assertEquals(26, calFromLdt.get(Calendar.SECOND));
        // nanoseconds -> milliseconds (truncates the remainder)
        assertEquals(123, calFromLdt.get(Calendar.MILLISECOND));

        // ----- Scenario 2: Pass an existing Calendar (should be returned unchanged) -----
        Calendar original = Calendar.getInstance();
        original.set(1999, Calendar.DECEMBER, 31, 23, 59, 59);
        original.set(Calendar.MILLISECOND, 999);
        Calendar calFromCalendar = LocalDateTimeConversions.toCalendar(original, DUMMY_CONVERTER);
        assertSame("When a Calendar is supplied it should be returned unchanged", original, calFromCalendar);
    }
}

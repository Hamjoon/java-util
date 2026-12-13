package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.MonthDay;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link ZonedDateTimeConversions#toMonthDay(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toMonthDay_17_STest {

    /** Simple stub implementation of {@link Converter} that supplies empty options. */
    private static class DummyConverter implements Converter {
        @Override
        public Map<String, Object> getOptions() {
            return Collections.emptyMap();
        }
    }

    private static final Converter DUMMY = new DummyConverter();

    @Test
    public void testToMonthDay() {
        // null input should yield null (converter may be null here because the method
        // returns early before accessing it)
        assertNull(ZonedDateTimeConversions.toMonthDay(null, null));

        // input already a MonthDay – should be returned unchanged (equals is sufficient)
        MonthDay monthDay = MonthDay.of(12, 25);
        assertEquals(monthDay, ZonedDateTimeConversions.toMonthDay(monthDay, DUMMY));

        // conversion from LocalDate
        LocalDate localDate = LocalDate.of(2023, 5, 17);
        MonthDay expectedFromDate = MonthDay.of(5, 17);
        assertEquals(expectedFromDate, ZonedDateTimeConversions.toMonthDay(localDate, DUMMY));

        // conversion from ISO‑8601 month‑day string ("--MM-dd")
        String monthDayString = "--05-17";
        assertEquals(expectedFromDate, ZonedDateTimeConversions.toMonthDay(monthDayString, DUMMY));

        // conversion from ZonedDateTime (zone is irrelevant for month‑day)
        ZonedDateTime zonedDateTime = ZonedDateTime.of(2023, 5, 17, 10, 30, 0, 0, ZoneId.of("UTC"));
        assertEquals(expectedFromDate, ZonedDateTimeConversions.toMonthDay(zonedDateTime, DUMMY));
    }
}

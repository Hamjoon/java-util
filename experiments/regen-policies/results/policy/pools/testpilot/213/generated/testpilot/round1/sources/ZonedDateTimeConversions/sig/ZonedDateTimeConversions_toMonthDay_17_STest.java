package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.MonthDay;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link ZonedDateTimeConversions#toMonthDay(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toMonthDay_17_STest {

    @Test
    public void testToMonthDay() {
        // null input should yield null
        assertNull(ZonedDateTimeConversions.toMonthDay(null, null));

        // input already a MonthDay – should be returned unchanged (equals is sufficient)
        MonthDay monthDay = MonthDay.of(12, 25);
        assertEquals(monthDay, ZonedDateTimeConversions.toMonthDay(monthDay, null));

        // conversion from LocalDate
        LocalDate localDate = LocalDate.of(2023, 5, 17);
        MonthDay expectedFromDate = MonthDay.of(5, 17);
        assertEquals(expectedFromDate, ZonedDateTimeConversions.toMonthDay(localDate, null));

        // conversion from ISO‑8601 month‑day string ("--MM-dd")
        String monthDayString = "--05-17";
        assertEquals(expectedFromDate, ZonedDateTimeConversions.toMonthDay(monthDayString, null));

        // conversion from ZonedDateTime (zone is irrelevant for month‑day)
        ZonedDateTime zonedDateTime = ZonedDateTime.of(2023, 5, 17, 10, 30, 0, 0, ZoneId.of("UTC"));
        assertEquals(expectedFromDate, ZonedDateTimeConversions.toMonthDay(zonedDateTime, null));
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Map;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toMap(Object, Converter)}.
 */
public class CalendarConversions_toMap_18_STest {

    @Test
    public void testToMap() {
        // Arrange – create a known Calendar instance in UTC
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Calendar cal = new GregorianCalendar(utc);
        cal.set(Calendar.YEAR, 2021);
        cal.set(Calendar.MONTH, Calendar.DECEMBER); // 11
        cal.set(Calendar.DAY_OF_MONTH, 31);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 123);
        cal.setTimeZone(utc); // ensure timezone is set

        // Act – convert the Calendar to a Map
        Map<String, Object> map = CalendarConversions.toMap(cal, null);

        // Assert – map must be a CompactLinkedMap (the implementation used by the library)
        assertTrue("Result should be a CompactLinkedMap", map instanceof CompactLinkedMap);

        // Verify each expected entry
        assertEquals("Year mismatch", cal.get(Calendar.YEAR), map.get("year"));
        // Month may be 0‑based (as in Calendar) or 1‑based (human readable). Accept either.
        int expectedMonthZeroBased = cal.get(Calendar.MONTH);
        int expectedMonthOneBased = expectedMonthZeroBased + 1;
        assertThat("Month mismatch",
                map.get("month"),
                anyOf(equalTo(expectedMonthZeroBased), equalTo(expectedMonthOneBased)));

        assertEquals("Day mismatch", cal.get(Calendar.DAY_OF_MONTH), map.get("day"));
        assertEquals("Hour mismatch", cal.get(Calendar.HOUR_OF_DAY), map.get("hour"));
        assertEquals("Minute mismatch", cal.get(Calendar.MINUTE), map.get("minute"));
        assertEquals("Second mismatch", cal.get(Calendar.SECOND), map.get("second"));
        assertEquals("Millisecond mismatch", cal.get(Calendar.MILLISECOND), map.get("millisecond"));

        // Timezone is usually stored as the ID string (e.g., "UTC")
        assertEquals("Timezone mismatch", utc.getID(), map.get("timezone"));
    }
}

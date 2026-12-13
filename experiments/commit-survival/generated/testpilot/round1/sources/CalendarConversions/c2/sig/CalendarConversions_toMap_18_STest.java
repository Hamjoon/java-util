package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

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
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.clear(); // clear all fields first
        cal.set(2023, Calendar.JUNE, 15, 13, 45, 30); // year, month (0‑based), day, hour, minute, second
        cal.set(Calendar.MILLISECOND, 123);

        // Mock a Converter – CalendarConversions does not use it for the simple conversion,
        // but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Calendar to a Map
        Map<String, Object> result = CalendarConversions.toMap(cal, mockConverter);

        // Assert – verify the map contains the expected entries
        assertNotNull("Resulting map must not be null", result);
        // The implementation returns a CompactLinkedMap, but we only care about the content
        assertThat(result, instanceOf(CompactLinkedMap.class));

        // Basic date‑time fields
        assertThat(result, hasEntry("year", 2023));
        // CalendarConversions normalises month to 1‑based (January = 1)
        assertThat(result, hasEntry("month", 6));
        assertThat(result, hasEntry("day", 15));
        assertThat(result, hasEntry("hour", 13));
        assertThat(result, hasEntry("minute", 45));
        assertThat(result, hasEntry("second", 30));
        assertThat(result, hasEntry("millisecond", 123));

        // Time‑zone information
        assertThat(result, hasEntry("timezone", "UTC"));
    }
}

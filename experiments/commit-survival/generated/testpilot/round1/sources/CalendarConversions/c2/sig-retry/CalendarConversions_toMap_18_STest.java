package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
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
        assertThat("Result should be a CompactLinkedMap", result, instanceOf(CompactLinkedMap.class));

        // Expected values
        String expectedDate = "2023-06-15";
        String expectedTime = "13:45:30.123";
        String expectedZone = "UTC";
        Long   expectedEpoch = cal.getTimeInMillis();

        // Verify map content
        assertThat(result, hasEntry("date", expectedDate));
        assertThat(result, hasEntry("time", expectedTime));
        assertThat(result, hasEntry("zone", expectedZone));
        assertThat(result, hasEntry("epochMillis", expectedEpoch));
    }
}

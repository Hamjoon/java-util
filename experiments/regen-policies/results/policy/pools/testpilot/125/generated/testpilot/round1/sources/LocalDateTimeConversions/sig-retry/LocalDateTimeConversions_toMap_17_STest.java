package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Tests for {@link LocalDateTimeConversions#toMap(Object, Converter)}.
 */
public class LocalDateTimeConversions_toMap_17_STest {

    @Test
    public void testToMap() {
        // Arrange – a known LocalDateTime instance
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 13, 45, 30, 123_456_789);

        // The Converter argument is not used by the implementation, but we provide a mock
        // to satisfy the method signature and to guard against accidental usage.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the LocalDateTime to a map
        Map<?, ?> result = LocalDateTimeConversions.toMap(ldt, mockConverter);

        // Assert – the result is a non‑null CompactMap with two top‑level entries: "date" and "time"
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Result should be a CompactMap", result instanceof CompactMap);
        assertEquals("Map should contain exactly 2 top‑level entries", 2, result.size());

        // Verify the "date" sub‑map
        Object dateObj = result.get("date");
        assertTrue("The \"date\" entry should be a Map", dateObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> dateMap = (Map<String, Object>) dateObj;
        assertEquals("Date map should contain exactly 3 entries", 3, dateMap.size());
        assertThat(dateMap, Matchers.hasEntry("year", 2023));
        assertThat(dateMap, Matchers.hasEntry("month", 5));
        assertThat(dateMap, Matchers.hasEntry("day", 17));

        // Verify the "time" sub‑map
        Object timeObj = result.get("time");
        assertTrue("The \"time\" entry should be a Map", timeObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> timeMap = (Map<String, Object>) timeObj;
        assertEquals("Time map should contain exactly 4 entries", 4, timeMap.size());
        assertThat(timeMap, Matchers.hasEntry("hour", 13));
        assertThat(timeMap, Matchers.hasEntry("minute", 45));
        assertThat(timeMap, Matchers.hasEntry("second", 30));
        assertThat(timeMap, Matchers.hasEntry("nano", 123_456_789));
    }
}

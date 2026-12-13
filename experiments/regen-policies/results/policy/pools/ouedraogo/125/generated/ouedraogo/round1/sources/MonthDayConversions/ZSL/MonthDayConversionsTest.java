package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.MonthDay;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link MonthDayConversions}.
 */
public class MonthDayConversionsTest {

    /**
     * Helper that creates a mock {@link Converter}. The {@code toMap} method does not use the
     * converter, so a mock is sufficient.
     */
    private static Converter mockConverter() {
        return Mockito.mock(Converter.class);
    }

    @Test
    public void testToMapReturnsCorrectValues() {
        // Arrange
        MonthDay monthDay = MonthDay.of(12, 25); // December 25th
        Converter converter = mockConverter();

        // Act
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);

        // Assert
        assertNotNull("Result map must not be null", result);
        assertThat("Result map should be an instance of CompactMap",
                result, instanceOf(CompactMap.class));

        assertEquals("Map should contain exactly two entries", 2, result.size());

        assertTrue("Map must contain key 'day'", result.containsKey("day"));
        assertTrue("Map must contain key 'month'", result.containsKey("month"));

        assertEquals("Day value should be 25", 25, result.get("day"));
        assertEquals("Month value should be 12", 12, result.get("month"));
    }

    @Test
    public void testToMapPreservesInsertionOrder() {
        // Arrange
        MonthDay monthDay = MonthDay.of(2, 29); // Leap day
        Converter converter = mockConverter();

        // Act
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);

        // Assert insertion order: first "day", then "month"
        Iterator<String> keyIter = result.keySet().iterator();
        List<String> keys = new ArrayList<>();
        while (keyIter.hasNext()) {
            keys.add(keyIter.next());
        }

        assertThat("Keys should be in insertion order", keys, contains("day", "month"));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullFromThrowsNPE() {
        // Arrange
        Converter converter = mockConverter();

        // Act
        MonthDayConversions.toMap(null, converter);

        // Expect NullPointerException from casting null to MonthDay
    }

    @Test(expected = ClassCastException.class)
    public void testToMapInvalidTypeThrowsClassCastException() {
        // Arrange
        String notAMonthDay = "2021-12-31";
        Converter converter = mockConverter();

        // Act
        MonthDayConversions.toMap(notAMonthDay, converter);

        // Expect ClassCastException because the object is not a MonthDay
    }
}

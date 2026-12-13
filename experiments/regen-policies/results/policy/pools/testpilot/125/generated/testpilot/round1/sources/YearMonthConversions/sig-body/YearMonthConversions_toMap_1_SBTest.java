package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.YearMonthConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.YearMonth;
import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;

public class YearMonthConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange
        YearMonth yearMonth = YearMonth.of(2023, 5);
        Converter converter = Mockito.mock(Converter.class); // not used by the method but required by signature

        // Act
        Map<String, Object> result = YearMonthConversions.toMap(yearMonth, converter);

        // Assert – basic map contract
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals("Year entry should match", 2023, result.get("year"));
        assertEquals("Month entry should match", 5, result.get("month"));

        // Assert – insertion order (CompactMap is built with insertionOrder())
        Iterator<Map.Entry<String, Object>> it = result.entrySet().iterator();
        assertTrue("First entry should exist", it.hasNext());
        Map.Entry<String, Object> first = it.next();
        assertEquals("First key should be 'year'", "year", first.getKey());
        assertEquals("First value should be the year", 2023, first.getValue());

        assertTrue("Second entry should exist", it.hasNext());
        Map.Entry<String, Object> second = it.next();
        assertEquals("Second key should be 'month'", "month", second.getKey());
        assertEquals("Second value should be the month", 5, second.getValue());

        assertFalse("No more entries should be present", it.hasNext());

        // Assert – concrete type is CompactMap
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toYearMonth_36_STest {

    @Test
    public void testToYearMonth() {
        // Arrange – a mock Converter that knows how to turn a specific String into a YearMonth
        Converter converter = Mockito.mock(Converter.class);
        YearMonth expectedFromString = YearMonth.of(2023, 7);
        Mockito.when(converter.convert("2023-07", YearMonth.class)).thenReturn(expectedFromString);

        // 1. Empty map (no "value" entry) should yield null
        Map<String, Object> emptyMap = new HashMap<>();
        assertNull("Empty source map must return null", MapConversions.toYearMonth(emptyMap, converter));

        // 2. When the map contains a YearMonth it should be returned unchanged (or equal)
        YearMonth sourceYearMonth = YearMonth.of(2022, 12);
        Map<String, Object> mapWithYearMonth = new HashMap<>();
        mapWithYearMonth.put("value", sourceYearMonth);
        YearMonth resultFromYearMonth = MapConversions.toYearMonth(mapWithYearMonth, converter);
        assertEquals("YearMonth source should be returned as‑is", sourceYearMonth, resultFromYearMonth);

        // 3. When the map contains a String the converter should be invoked and its result returned
        Map<String, Object> mapWithString = new HashMap<>();
        mapWithString.put("value", "2023-07");
        YearMonth resultFromString = MapConversions.toYearMonth(mapWithString, converter);
        assertEquals("String source should be converted via the Converter", expectedFromString, resultFromString);

        // Verify that the mock was used exactly as expected
        Mockito.verify(converter, Mockito.times(1)).convert("2023-07", YearMonth.class);
        Mockito.verifyNoMoreInteractions(converter);
    }
}

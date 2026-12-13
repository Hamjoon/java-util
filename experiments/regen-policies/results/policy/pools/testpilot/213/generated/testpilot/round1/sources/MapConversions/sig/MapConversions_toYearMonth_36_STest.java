package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.YearMonth;

import static org.junit.Assert.*;

public class MapConversions_toYearMonth_36_STest {

    @Test
    public void testToYearMonth() {
        // Arrange – a mock Converter that knows how to turn a specific String into a YearMonth
        Converter converter = Mockito.mock(Converter.class);
        YearMonth expectedFromString = YearMonth.of(2023, 7);
        Mockito.when(converter.convert("2023-07", YearMonth.class)).thenReturn(expectedFromString);

        // 1. Null input should yield null
        assertNull("Null source must return null", MapConversions.toYearMonth(null, converter));

        // 2. When the source is already a YearMonth it should be returned unchanged (or equal)
        YearMonth sourceYearMonth = YearMonth.of(2022, 12);
        YearMonth resultFromYearMonth = MapConversions.toYearMonth(sourceYearMonth, converter);
        assertEquals("YearMonth source should be returned as‑is", sourceYearMonth, resultFromYearMonth);

        // 3. When the source is a String the converter should be invoked and its result returned
        YearMonth resultFromString = MapConversions.toYearMonth("2023-07", converter);
        assertEquals("String source should be converted via the Converter", expectedFromString, resultFromString);

        // Verify that the mock was used exactly as expected
        Mockito.verify(converter, Mockito.times(1)).convert("2023-07", YearMonth.class);
        Mockito.verifyNoMoreInteractions(converter);
    }
}

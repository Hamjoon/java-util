package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.MonthDay;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toMonthDay(Object, Converter)}.
 */
public class MapConversions_toMonthDay_33_STest {

    @Test
    public void testToMonthDay() {
        // Arrange – create a mock Converter that knows how to turn the test map into a MonthDay
        Converter converter = Mockito.mock(Converter.class);
        MonthDay expected = MonthDay.of(12, 25); // December 25th

        // Build the map that MapConversions expects for a MonthDay conversion
        Map<String, Object> monthDayMap = new HashMap<>();
        monthDayMap.put("month", 12);
        monthDayMap.put("day", 25);

        // The MapConversions implementation is expected to delegate to Converter.convert(...)
        Mockito.when(converter.convert(monthDayMap, MonthDay.class)).thenReturn(expected);

        // Act – invoke the method under test
        MonthDay actual = MapConversions.toMonthDay(monthDayMap, converter);

        // Assert – the result should be the MonthDay we configured the mock to return
        assertEquals("The MonthDay returned by toMonthDay should match the expected value",
                     expected, actual);

        // Verify – ensure the converter was called exactly as we expect
        Mockito.verify(converter, Mockito.times(1)).convert(monthDayMap, MonthDay.class);
    }
}

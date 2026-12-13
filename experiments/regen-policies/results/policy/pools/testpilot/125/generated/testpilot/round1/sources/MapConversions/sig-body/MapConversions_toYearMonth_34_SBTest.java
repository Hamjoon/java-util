package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toYearMonth_34_SBTest {

    @Test
    public void testToYearMonth() {
        // Arrange – create a map that contains both YEAR and MONTH entries
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.YEAR, "2022");   // values can be any type; they will be converted
        map.put(MapConversions.MONTH, "5");

        // Mock a Converter that knows how to turn the supplied values into ints
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("2022", int.class)).thenReturn(2022);
        Mockito.when(converter.convert("5", int.class)).thenReturn(5);

        // Act – invoke the method under test
        YearMonth result = MapConversions.toYearMonth(map, converter);

        // Assert – the result must be the expected YearMonth instance
        assertEquals(YearMonth.of(2022, 5), result);

        // Verify that the converter was asked to convert both entries
        Mockito.verify(converter).convert("2022", int.class);
        Mockito.verify(converter).convert("5", int.class);
    }
}

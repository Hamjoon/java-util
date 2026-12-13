package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.LocalTime;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code MapConversions.toLocalTime(Object, Converter)} method.
 */
public class MapConversions_toLocalTime_25_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – create a map that contains the required hour/minute (and optional second/nano) entries.
        Map<String, Object> map = new CompactMap<>();
        map.put(MapConversions.HOUR,   "12");
        map.put(MapConversions.MINUTE, "34");
        map.put(MapConversions.SECOND, "56");
        map.put(MapConversions.NANOS,  "123456789");

        // Mock a Converter that simply returns the integer value of the supplied String.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("12", int.class)).thenReturn(12);
        Mockito.when(converter.convert("34", int.class)).thenReturn(34);
        Mockito.when(converter.convert("56", int.class)).thenReturn(56);
        Mockito.when(converter.convert("123456789", int.class)).thenReturn(123456789);

        // Act – invoke the method under test.
        LocalTime result = MapConversions.toLocalTime(map, converter);

        // Assert – the result should be the expected LocalTime instance.
        assertEquals(LocalTime.of(12, 34, 56, 123456789), result);
    }
}

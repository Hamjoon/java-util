package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link MapConversions#toLocalTime(Object, Converter)}.
 */
public class MapConversions_toLocalTime_25_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – create a map that contains the required hour/minute (and optional second/nanos) entries
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.HOUR, "10");
        map.put(MapConversions.MINUTE, "20");
        map.put(MapConversions.SECOND, "30");
        map.put(MapConversions.NANOS, "4000000");

        // Mock a Converter that simply parses the supplied String values to int
        Converter converter = Mockito.mock(Converter.class);
        when(converter.convert(eq("10"), eq(int.class))).thenReturn(10);
        when(converter.convert(eq("20"), eq(int.class))).thenReturn(20);
        when(converter.convert(eq("30"), eq(int.class))).thenReturn(30);
        when(converter.convert(eq("4000000"), eq(int.class))).thenReturn(4_000_000);

        // Act – invoke the method under test
        LocalTime result = MapConversions.toLocalTime(map, converter);

        // Assert – the result should be the LocalTime built from the supplied values
        LocalTime expected = LocalTime.of(10, 20, 30, 4_000_000);
        assertEquals("The LocalTime produced from the map is not as expected", expected, result);
    }
}

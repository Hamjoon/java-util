package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toLocalTime_25_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange: create a map that contains the required hour/minute/second/nanos entries
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.HOUR, "10");
        map.put(MapConversions.MINUTE, "20");
        map.put(MapConversions.SECOND, "30");
        map.put(MapConversions.NANOS, "4000000");

        // Mock a Converter that simply parses the supplied String values to int
        Converter converter = mock(Converter.class);
        when(converter.convert("10", int.class)).thenReturn(10);
        when(converter.convert("20", int.class)).thenReturn(20);
        when(converter.convert("30", int.class)).thenReturn(30);
        when(converter.convert("4000000", int.class)).thenReturn(4_000_000);

        // Act: invoke the method under test
        LocalTime result = MapConversions.toLocalTime(map, converter);

        // Assert: the result should be the LocalTime built from the supplied values
        LocalTime expected = LocalTime.of(10, 20, 30, 4_000_000);
        assertEquals("The LocalTime produced does not match the expected value.", expected, result);
    }
}

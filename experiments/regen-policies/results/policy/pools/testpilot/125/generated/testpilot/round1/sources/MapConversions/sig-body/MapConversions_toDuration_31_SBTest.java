package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link MapConversions#toDuration(Object, Converter)}.
 */
public class MapConversions_toDuration_31_SBTest {

    @Test
    public void testToDuration() {
        // Arrange – create a map that contains the required SECONDS entry
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 5L);          // seconds value
        map.put(MapConversions.NANOS, 123_456_789);   // nanos value

        // Mock a Converter that simply returns the supplied values cast to the requested type
        Converter converter = Mockito.mock(Converter.class);
        when(converter.convert(5L, long.class)).thenReturn(5L);
        when(converter.convert(123_456_789, int.class)).thenReturn(123_456_789);

        // Act – invoke the method under test
        Duration result = MapConversions.toDuration(map, converter);

        // Assert – the result must be the expected Duration
        Duration expected = Duration.ofSeconds(5L, 123_456_789);
        assertEquals(expected, result);

        // Verify that the converter was called exactly as the implementation expects
        verify(converter).convert(5L, long.class);
        verify(converter).convert(123_456_789, int.class);
    }
}

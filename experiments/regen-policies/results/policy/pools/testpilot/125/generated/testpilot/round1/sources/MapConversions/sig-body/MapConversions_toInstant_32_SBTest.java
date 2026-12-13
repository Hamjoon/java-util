package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactMap;
import java.time.Instant;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toInstant_32_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: create a map that contains the required SECONDS and NANOS entries
        Map<String, Object> map = new CompactMap<>();
        long expectedSeconds = 1_620_000_000L; // arbitrary epoch seconds
        long expectedNanos   = 123_456_789L;   // arbitrary nanosecond adjustment
        map.put(MapConversions.SECONDS, expectedSeconds);
        map.put(MapConversions.NANOS,   expectedNanos);

        // Mock a Converter that simply returns the long values it receives
        @SuppressWarnings("unchecked")
        Converter converter = mock(Converter.class);
        when(converter.convert(expectedSeconds, long.class)).thenReturn(expectedSeconds);
        when(converter.convert(expectedNanos, long.class)).thenReturn(expectedNanos);

        // Act: invoke the static toInstant method
        Instant result = MapConversions.toInstant(map, converter);

        // Assert: the result should be the Instant built from the supplied seconds and nanos
        Instant expected = Instant.ofEpochSecond(expectedSeconds, expectedNanos);
        assertEquals("Instant should be built from map's SECONDS and NANOS values", expected, result);

        // Verify that the converter was called exactly as expected
        verify(converter, times(1)).convert(expectedSeconds, long.class);
        verify(converter, times(1)).convert(expectedNanos, long.class);
        verifyNoMoreInteractions(converter);
    }
}

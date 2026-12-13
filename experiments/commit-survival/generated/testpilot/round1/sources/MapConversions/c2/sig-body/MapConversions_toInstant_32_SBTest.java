package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class MapConversions_toInstant_32_SBTest {

    @Test
    public void testToInstant() throws Exception {
        // Obtain the constant field names from MapConversions via reflection
        String SECONDS = (String) MapConversions.class.getDeclaredField("SECONDS").get(null);
        String NANOS   = (String) MapConversions.class.getDeclaredField("NANOS").get(null);

        // Build a map that contains both seconds and nanos entries
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(SECONDS, "1622548800");   // epoch seconds as a String
        map.put(NANOS,   123456789L);      // nanos as a Long

        // Mock a Converter that can convert the map values to long
        Converter converter = Mockito.mock(Converter.class);
        // When converting the seconds value, return the parsed long
        when(converter.convert(eq("1622548800"), eq(long.class))).thenReturn(1622548800L);
        // When converting the nanos value, return the same long value
        when(converter.convert(eq(123456789L), eq(long.class))).thenReturn(123456789L);

        // Call the method under test
        Instant result = MapConversions.toInstant(map, converter);

        // Verify that the converter was called exactly twice with the expected arguments
        verify(converter, times(1)).convert(eq("1622548800"), eq(long.class));
        verify(converter, times(1)).convert(eq(123456789L), eq(long.class));

        // Expected Instant: epoch second 1622548800 with 123456789 nanos
        Instant expected = Instant.ofEpochSecond(1622548800L, 123456789L);
        assertEquals("The Instant returned by toInstant should match the expected value", expected, result);
    }
}

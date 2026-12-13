package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toLong(Object, Converter)}.
 */
public class MapConversions_toLong_5_SBTest {

    @Test
    public void testToLong() {
        // Create a mock Converter that knows how to turn a numeric String into a Long.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("123", Long.class)).thenReturn(123L);

        // 1️⃣ Map containing a String that needs conversion via the Converter.
        Map<String, Object> mapWithString = new HashMap<>();
        mapWithString.put("value", "123");
        Long fromMapString = MapConversions.toLong(mapWithString, converter);
        assertEquals(Long.valueOf(123L), fromMapString);
        // Verify that the converter was actually invoked.
        Mockito.verify(converter).convert("123", Long.class);

        // Reset the mock to isolate the next scenario.
        Mockito.reset(converter);

        // 2️⃣ Map containing a direct Long instance – should be returned unchanged and never call the Converter.
        Map<String, Object> mapWithLong = new HashMap<>();
        mapWithLong.put("value", 456L);
        Long fromMapLong = MapConversions.toLong(mapWithLong, converter);
        assertEquals(Long.valueOf(456L), fromMapLong);
        // No interaction with the mock Converter should have occurred.
        Mockito.verifyNoInteractions(converter);

        // 3️⃣ Null input – the method should gracefully return null.
        assertNull(MapConversions.toLong(null, converter));
    }
}

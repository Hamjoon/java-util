package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toAtomicLong_16_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a mock Converter (no interaction expected for simple values)
        Converter mockConverter = mock(Converter.class);

        // Prepare input maps – the MapConversions API expects a Map with a "value" entry
        Map<String, Object> longMap = new HashMap<>();
        longMap.put("value", 123L);

        Map<String, Object> stringMap = new HashMap<>();
        stringMap.put("value", "456");

        Map<String, Object> primitiveMap = new HashMap<>();
        primitiveMap.put("value", 789L);   // autoboxed long is fine

        // Act – convert the maps to AtomicLong
        AtomicLong fromLong = MapConversions.toAtomicLong(longMap, mockConverter);
        AtomicLong fromString = MapConversions.toAtomicLong(stringMap, mockConverter);
        AtomicLong fromPrimitive = MapConversions.toAtomicLong(primitiveMap, mockConverter);

        // Assert – the resulting AtomicLongs contain the expected values
        assertNotNull("Result should not be null for Long input", fromLong);
        assertEquals("AtomicLong value should match Long input", 123L, fromLong.get());

        assertNotNull("Result should not be null for String input", fromString);
        assertEquals("AtomicLong value should match numeric String input", 456L, fromString.get());

        assertNotNull("Result should not be null for primitive long input", fromPrimitive);
        assertEquals("AtomicLong value should match primitive long input", 789L, fromPrimitive.get());
    }
}

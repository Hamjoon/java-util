package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SealableMap#putAll(Map)}.
 */
public class SealableMap_putAll_14_STest {

    @Test
    public void testPutAll() {
        // Create a SealableMap and a source map with some entries.
        SealableMap<String, Integer> sealableMap = new SealableMap<>();
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);

        // Verify that putAll correctly copies all entries.
        sealableMap.putAll(source);
        assertEquals(Integer.valueOf(1), sealableMap.get("one"));
        assertEquals(Integer.valueOf(2), sealableMap.get("two"));
        assertEquals(2, sealableMap.size());

        // Seal the map – after this it must reject any mutating operation.
        sealableMap.seal();

        // Attempt to putAll after sealing; expect an IllegalStateException.
        Map<String, Integer> additional = new HashMap<>();
        additional.put("three", 3);
        try {
            sealableMap.putAll(additional);
            fail("Expected IllegalStateException when calling putAll on a sealed map");
        } catch (IllegalStateException expected) {
            // Expected path – the map is sealed and cannot be modified.
        }

        // Ensure the map's contents have not changed after the failed putAll.
        assertNull(sealableMap.get("three"));
        assertEquals(2, sealableMap.size());
    }
}

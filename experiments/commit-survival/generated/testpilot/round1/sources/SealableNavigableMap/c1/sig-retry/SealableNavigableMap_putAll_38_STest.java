package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SealableNavigableMap#putAll(Map)}.
 */
public class SealableNavigableMap_putAll_38_STest {

    @Test
    public void testPutAll() {
        // Prepare a source map with several entries.
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);
        source.put("gamma", 3);

        // Create the SealableNavigableMap and invoke putAll.
        // Explicit generic type arguments are required for the constructor.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();
        map.putAll(source);

        // Verify that all entries have been copied correctly.
        assertEquals("Map should contain three entries after putAll", 3, map.size());
        assertEquals(Integer.valueOf(1), map.get("alpha"));
        assertEquals(Integer.valueOf(2), map.get("beta"));
        assertEquals(Integer.valueOf(3), map.get("gamma"));

        // Seal the map – further modifications must be prohibited.
        map.seal();

        // Attempting to putAll after sealing should raise IllegalStateException.
        Map<String, Integer> extra = new HashMap<>();
        extra.put("delta", 4);
        try {
            map.putAll(extra);
            fail("Expected IllegalStateException when calling putAll on a sealed map");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes.
        }
    }
}

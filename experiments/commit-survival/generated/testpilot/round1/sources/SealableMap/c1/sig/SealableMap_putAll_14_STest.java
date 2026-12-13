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
        SealableMap<String, Integer> sealable = new SealableMap<>();
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);

        // Verify that putAll copies all entries correctly.
        sealable.putAll(source);
        assertEquals("Map should contain two entries after putAll", 2, sealable.size());
        assertEquals(Integer.valueOf(1), sealable.get("alpha"));
        assertEquals(Integer.valueOf(2), sealable.get("beta"));

        // Seal the map – after this point any mutating operation must fail.
        sealable.seal();

        // Attempt to putAll again and expect an IllegalStateException.
        Map<String, Integer> extra = new HashMap<>();
        extra.put("gamma", 3);
        try {
            sealable.putAll(extra);
            fail("Expected IllegalStateException when calling putAll on a sealed map");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes.
        }
    }
}

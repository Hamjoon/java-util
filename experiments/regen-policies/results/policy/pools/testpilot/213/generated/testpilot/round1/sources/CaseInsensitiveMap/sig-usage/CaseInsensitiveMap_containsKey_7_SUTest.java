package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#containsKey(Object)}.
 */
public class CaseInsensitiveMap_containsKey_7_SUTest {

    @Test
    public void testContainsKey() {
        // Create a CaseInsensitiveMap and populate it with keys of varying case.
        Map<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 1);
        map.put("BETA", 2);
        map.put("GaMmA", 3);

        // Same case – should be true.
        assertTrue("Exact case key should be found", map.containsKey("Alpha"));
        assertTrue("Exact case key should be found", map.containsKey("BETA"));
        assertTrue("Exact case key should be found", map.containsKey("GaMmA"));

        // Different case – should still be true because the map is case‑insensitive.
        assertTrue("Different case key should be found", map.containsKey("alpha"));
        assertTrue("Different case key should be found", map.containsKey("beta"));
        assertTrue("Different case key should be found", map.containsKey("gamma"));
        assertTrue("Mixed case key should be found", map.containsKey("AlPhA"));
        assertTrue("Mixed case key should be found", map.containsKey("bEtA"));
        assertTrue("Mixed case key should be found", map.containsKey("GAMMA"));

        // Key that was never added – should be false.
        assertFalse("Non‑existent key should not be found", map.containsKey("delta"));

        // Null handling – the map permits a null key like a regular HashMap.
        map.put(null, 99);
        assertTrue("Null key should be found after insertion", map.containsKey(null));
        map.remove(null);
        assertFalse("Null key should not be found after removal", map.containsKey(null));

        // Non‑String object – should be treated as a distinct key and return false
        // because the map only stores String keys (generic type enforces this at compile time).
        assertFalse("Non‑String key should not be found", map.containsKey(123));
    }
}

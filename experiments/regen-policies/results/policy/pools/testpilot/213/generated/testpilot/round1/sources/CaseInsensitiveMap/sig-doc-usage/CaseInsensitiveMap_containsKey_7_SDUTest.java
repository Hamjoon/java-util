package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#containsKey(Object)}.
 */
public class CaseInsensitiveMap_containsKey_7_SDUTest {

    @Test
    public void testContainsKey() {
        // Create a case‑insensitive map and populate it with a mixed‑case key.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put(null, 99);               // also test a null key

        // 1. Verify that the original key is found.
        assertTrue("Exact key should be found", map.containsKey("KeyOne"));

        // 2. Verify case‑insensitive matches.
        assertTrue("Lower‑case variant should be found", map.containsKey("keyone"));
        assertTrue("Upper‑case variant should be found", map.containsKey("KEYONE"));
        assertTrue("Mixed‑case variant should be found", map.containsKey("KeYoNe"));

        // 3. Verify a non‑existent key returns false.
        assertFalse("Different key should not be found", map.containsKey("keytwo"));

        // 4. Verify null handling – map contains a null key, so containsKey(null) must be true.
        assertTrue("Null key should be found after insertion", map.containsKey(null));

        // 5. Verify that a non‑String key works unchanged (raw type usage).
        @SuppressWarnings("unchecked")
        Map rawMap = new CaseInsensitiveMap(); // raw map to allow non‑String keys
        rawMap.put(123, "numeric");
        assertTrue("Non‑String key should be found as‑is", rawMap.containsKey(123));
        assertFalse("Different numeric key should not be found", rawMap.containsKey(124));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the {@code putAll} method of {@link CaseInsensitiveMap}.
 */
public class CaseInsensitiveMap_putAll_6_STest {

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Test
    public void testPutAll() {
        // Create a CaseInsensitiveMap and pre‑populate it with a couple of entries.
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("One", 1);
        ciMap.put("Two", 2);
        // Verify the initial state.
        assertEquals(Integer.valueOf(1), ciMap.get("ONE"));
        assertEquals(Integer.valueOf(2), ciMap.get("two"));
        assertEquals(2, ciMap.size());

        // Build a source map that contains:
        //  - a new key with a different case,
        //  - a key that collides case‑insensitively with an existing entry,
        //  - a non‑String key (should be stored unchanged).
        // Use a raw Map so that non‑String keys are allowed at compile time.
        Map source = new HashMap();
        source.put("one", 10);          // should replace the existing "One" entry
        source.put("THREE", 3);         // new entry, different case
        source.put(42, 42);             // non‑String key, should be added as‑is

        // Perform the putAll operation.
        ciMap.putAll(source);

        // After putAll the map should contain three entries:
        // - "One"/"one" key now maps to 10 (overwritten)
        // - "Three" key maps to 3 (added)
        // - Integer key 42 maps to 42 (added unchanged)
        assertEquals(3, ciMap.size());

        // Verify case‑insensitive retrieval for the overwritten key.
        assertEquals(Integer.valueOf(10), ciMap.get("ONE"));
        assertEquals(Integer.valueOf(10), ciMap.get("one"));
        // Verify the newly added string key works with any case.
        assertEquals(Integer.valueOf(3), ciMap.get("three"));
        assertEquals(Integer.valueOf(3), ciMap.get("THREE"));
        // Verify the non‑String key is present and unchanged.
        assertTrue(ciMap.containsKey(42));
        assertEquals(Integer.valueOf(42), ciMap.get(42));

        // Ensure that the original case of the stored key for the new entry
        // is the one supplied by the source map (i.e., "THREE").
        // The map's keySet returns the original key objects.
        boolean foundOriginalCase = false;
        for (Object key : ciMap.keySet()) {
            if (key instanceof String && ((String) key).equals("THREE")) {
                foundOriginalCase = true;
                break;
            }
        }
        assertTrue("Original case of the inserted key should be preserved", foundOriginalCase);
    }
}

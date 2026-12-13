package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests the {@code put(K, V)} method of {@link CaseInsensitiveMap}.
 * Verifies that string keys are treated case‑insensitively and that
 * non‑string keys are stored unchanged.
 */
public class CaseInsensitiveMap_put_4_SBTest {

    @Test
    public void testPut() {
        // Create a fresh map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // 1. Insert a string key with mixed case
        Integer previous = map.put("Foo", 1);
        assertNull("First insertion should return null", previous);
        assertEquals("Map should contain the inserted value", Integer.valueOf(1), map.get("Foo"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2. Insert the same logical key using a different case
        Integer previous2 = map.put("foo", 2);
        assertEquals("Second insertion with different case should return the old value", Integer.valueOf(1), previous2);
        assertEquals("Value should be replaced with the new one", Integer.valueOf(2), map.get("FOO"));
        assertEquals("Map size must still be 1 because the key is case‑insensitive", 1, map.size());

        // 3. Verify that retrieval works with any case
        assertEquals("Retrieval with upper‑case key", Integer.valueOf(2), map.get("FOO"));
        assertEquals("Retrieval with lower‑case key", Integer.valueOf(2), map.get("foo"));
        assertEquals("Retrieval with mixed‑case key", Integer.valueOf(2), map.get("fOo"));

        // 4. Insert a non‑String key and ensure it is stored normally
        @SuppressWarnings({ "unchecked", "rawtypes" })
        Map rawMap = (Map) map; // cast to raw map for non‑String key
        Integer previous3 = (Integer) rawMap.put(123, 3);
        assertNull("First insertion of non‑String key should return null", previous3);
        assertEquals("Non‑String key should be retrievable", Integer.valueOf(3), (Integer) rawMap.get(123));
        assertEquals("Map size should now be 2 (one string key, one non‑String key)", 2, map.size());

        // 5. Ensure that a String that looks like the Integer key is treated separately
        Integer previous4 = map.put("123", 4);
        assertNull("String key \"123\" is distinct from Integer key 123", previous4);
        assertEquals("String key \"123\" should retrieve its own value", Integer.valueOf(4), map.get("123"));
        assertEquals("Integer key 123 should still retrieve its original value", Integer.valueOf(3), (Integer) rawMap.get(123));
        assertEquals("Map size should now be 3", 3, map.size());
    }
}

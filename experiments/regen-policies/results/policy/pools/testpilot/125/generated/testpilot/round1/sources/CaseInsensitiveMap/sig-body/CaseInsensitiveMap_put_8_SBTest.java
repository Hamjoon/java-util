package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_put_8_SBTest {

    @Test
    public void testPut() {
        // Create a CaseInsensitiveMap instance
        CaseInsensitiveMap<Object, Object> map = new CaseInsensitiveMap<>();

        // 1. Put a String key with mixed case and verify the return value is null (no previous mapping)
        Object previous = map.put("Key", "value1");
        assertNull("First insertion should return null", previous);
        assertEquals("Map should contain the inserted value", "value1", map.get("Key"));
        assertEquals("Map should contain the inserted value regardless of case", "value1", map.get("kEy"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2. Put another entry with the same key but different case and verify the previous value is returned
        previous = map.put("key", "value2");
        assertEquals("Second insertion with case‑insensitive key should return previous value", "value1", previous);
        assertEquals("Value should be replaced with the new one", "value2", map.get("KEY"));
        assertEquals("Map size should remain 1 after overwriting case‑insensitive key", 1, map.size());

        // 3. Put a non‑String key and verify it is stored separately
        previous = map.put(42, "intValue");
        assertNull("Insertion of a non‑String key should return null (no previous mapping)", previous);
        assertEquals("Non‑String key should retrieve its value", "intValue", map.get(42));
        assertEquals("Map size should now be 2 (one case‑insensitive String key + one non‑String key)", 2, map.size());

        // 4. Ensure that the original String key object is not the one stored internally (it is wrapped)
        // The internal map uses a case‑insensitive wrapper, so the key instance retrieved from entrySet
        // should not be the original String instance.
        boolean originalKeyFound = false;
        for (Object entryObj : map.entrySet()) {
            java.util.Map.Entry<?, ?> entry = (java.util.Map.Entry<?, ?>) entryObj;
            if (entry.getKey() instanceof String) {
                if (entry.getKey() == "Key") {
                    originalKeyFound = true;
                }
            }
        }
        assertFalse("The original String instance should be wrapped, not stored directly", originalKeyFound);
    }
}

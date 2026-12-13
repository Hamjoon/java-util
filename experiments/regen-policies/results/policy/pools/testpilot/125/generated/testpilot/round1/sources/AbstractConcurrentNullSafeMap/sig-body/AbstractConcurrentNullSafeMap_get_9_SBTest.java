package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_get_9_SBTest {

    @Test
    public void testGet() {
        // Create a concrete instance of the abstract class using an internal ConcurrentHashMap.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {
            // No additional implementation required for this test.
        };

        // Populate the map with various combinations of null / non‑null keys and values.
        map.put("normalKey", "normalValue");   // regular key/value
        map.put(null, "valueForNullKey");      // null key, non‑null value
        map.put("keyForNullValue", null);      // non‑null key, null value

        // Verify that a normal entry is retrieved correctly.
        assertEquals("normalValue", map.get("normalKey"));

        // Verify that a null key is handled safely and returns the associated value.
        assertEquals("valueForNullKey", map.get(null));

        // Verify that a null value is unmasked back to null on retrieval.
        assertNull(map.get("keyForNullValue"));

        // Verify that a missing key returns null (the standard Map contract).
        assertNull(map.get("missingKey"));
    }
}

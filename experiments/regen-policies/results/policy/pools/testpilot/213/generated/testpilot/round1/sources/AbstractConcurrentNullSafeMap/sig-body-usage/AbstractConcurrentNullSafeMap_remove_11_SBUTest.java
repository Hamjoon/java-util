package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_remove_11_SBUTest {

    /**
     * Tests the {@code remove(Object)} implementation of {@link AbstractConcurrentNullSafeMap}.
     * <p>
     * The test verifies:
     * <ul>
     *   <li>Removal of an existing key returns the previous value.</li>
     *   <li>Removal of a non‑existent key returns {@code null}.</li>
     *   <li>Null keys are correctly masked/unmasked.</li>
     *   <li>Null values are correctly handled (the method returns {@code null} but the entry is removed).</li>
     * </ul>
     */
    @Test
    public void testRemove() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {
            // No additional implementation required for the test.
        };

        // 1. Normal key/value removal
        map.put("key1", "value1");
        assertEquals("value1", map.remove("key1"));
        assertNull("Key should no longer be present after removal", map.get("key1"));
        assertNull("Removing a missing key should return null", map.remove("missing"));

        // 2. Null key handling
        map.put(null, "nullKeyValue");
        assertEquals("nullKeyValue", map.remove(null));
        assertNull("Null key should be removed", map.get(null));

        // 3. Null value handling
        map.put("keyWithNullValue", null);
        assertNull("Removing a key whose value is null should return null", map.remove("keyWithNullValue"));
        assertNull("Key should be removed even if its value was null", map.get("keyWithNullValue"));
    }
}

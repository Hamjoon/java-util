package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#containsValue(Object)}.
 */
public class AbstractConcurrentNullSafeMap_containsValue_8_STest {

    @Test
    public void testContainsValue() {
        // Use the concrete implementation provided by the library.
        ConcurrentNullSafeHashMap<String, String> map = new ConcurrentNullSafeHashMap<>();

        // Populate the map with distinct values.
        map.put("key1", "alpha");
        map.put("key2", "beta");
        map.put("key3", "gamma");

        // Positive checks – the values we inserted must be reported as present.
        assertTrue("Map should contain value \"alpha\"", map.containsValue("alpha"));
        // Use a different String instance that is equal to the stored value.
        assertTrue("Map should contain an equal value \"beta\" (different instance)",
                map.containsValue(new String("beta")));

        // Negative check – a value that was never added must not be reported.
        assertFalse("Map should not contain value \"delta\"", map.containsValue("delta"));

        // Verify that removal updates the result of containsValue().
        map.remove("key1"); // removes the entry with value "alpha"
        assertFalse("After removal, map should no longer contain value \"alpha\"",
                map.containsValue("alpha"));

        // Null handling – the null‑safe map should never report a null value as present.
        // (Putting a null value is ignored by the implementation, but we still verify the contract.)
        assertFalse("Map should not contain null as a value", map.containsValue(null));
    }
}

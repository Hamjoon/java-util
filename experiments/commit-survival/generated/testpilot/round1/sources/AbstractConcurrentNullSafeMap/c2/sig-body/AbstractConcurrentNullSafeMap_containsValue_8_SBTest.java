package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractConcurrentNullSafeMap_containsValue_8_SBTest {

    @Test
    public void testContainsValue() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractConcurrentNullSafeMap<String, Object> map = new AbstractConcurrentNullSafeMap<String, Object>() {};

        // 1. Verify that a non‑null value is found.
        map.put("key1", "value1");
        assertTrue("Map should contain the inserted non‑null value", map.containsValue("value1"));
        assertFalse("Map should not contain a value that was never added", map.containsValue("absent"));

        // 2. Verify that a null value is handled via the NullSentinel.
        map.put("key2", null);
        // The public API should treat null as a legitimate value.
        assertTrue("Map should report that it contains a null value", map.containsValue(null));

        // 3. Ensure that containsValue still works for other entries after a null insertion.
        assertTrue("Map should still contain the earlier non‑null value", map.containsValue("value1"));
    }
}

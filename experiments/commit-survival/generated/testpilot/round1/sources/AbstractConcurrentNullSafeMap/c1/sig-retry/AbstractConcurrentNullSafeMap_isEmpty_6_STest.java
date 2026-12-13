package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeMap;   // concrete implementation
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#isEmpty()}.
 */
public class AbstractConcurrentNullSafeMap_isEmpty_6_STest {

    @Test
    public void testIsEmpty() {
        // Create a concrete instance of the abstract map.
        AbstractConcurrentNullSafeMap<String, String> map = new ConcurrentNullSafeMap<>();

        // 1. Fresh map must be empty.
        assertTrue("Map should be empty immediately after construction", map.isEmpty());
        assertThat(map.size(), Matchers.is(0));

        // 2. Adding a non‑null entry makes it non‑empty.
        map.put("key1", "value1");
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());
        assertThat(map.size(), Matchers.is(1));

        // 3. Removing the entry restores emptiness.
        map.remove("key1");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());
        assertThat(map.size(), Matchers.is(0));

        // 4. Null keys/values are ignored – they must not affect emptiness.
        map.put(null, "value");
        map.put("key2", null);
        // The map should still be empty because nulls are not stored.
        assertTrue("Map should remain empty when only null keys/values are added", map.isEmpty());
        assertThat(map.size(), Matchers.is(0));
    }
}

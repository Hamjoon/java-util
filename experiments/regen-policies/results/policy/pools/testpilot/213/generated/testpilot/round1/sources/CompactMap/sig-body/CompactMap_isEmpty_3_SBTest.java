package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CompactMap#isEmpty()}.
 */
public class CompactMap_isEmpty_3_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a new CompactMap – it should be empty initially.
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Newly created CompactMap must be empty", map.isEmpty());

        // Add an entry and verify that the map is no longer empty.
        map.put("key", 42);
        assertFalse("CompactMap should report non‑empty after a put()", map.isEmpty());

        // Remove the entry (using clear) and verify that it becomes empty again.
        map.clear();
        assertTrue("CompactMap should be empty after clear()", map.isEmpty());
    }
}

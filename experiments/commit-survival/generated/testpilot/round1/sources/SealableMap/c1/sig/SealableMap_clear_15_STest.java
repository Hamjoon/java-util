package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealableMap_clear_15_STest {

    @Test
    public void testClear() {
        // Create a SealableMap and populate it with some entries
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify that the map contains the expected entries
        assertEquals(3, map.size());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsValue(2));

        // Clear the map and verify it is empty
        map.clear();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey("one"));
        assertFalse(map.containsValue(1));

        // Re‑populate, seal the map and ensure clear() throws an exception
        map.put("alpha", 10);
        map.put("beta", 20);
        map.seal(); // make the map immutable

        try {
            map.clear();
            fail("Expected IllegalStateException when clearing a sealed map");
        } catch (IllegalStateException e) {
            // Expected exception – verify the map still contains its entries
            assertEquals(2, map.size());
            assertThat(map.keySet(), containsInAnyOrder("alpha", "beta"));
        }
    }
}

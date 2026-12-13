package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code clear()} method of {@link SealableMap}.
 */
public class SealableMap_clear_15_STest {

    @Test
    public void testClear() {
        // -----------------------------------------------------------------
        // 1. Normal operation – map contains entries, clear removes them.
        // -----------------------------------------------------------------
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("one", 1);
        map.put("two", 2);

        // Verify the map is populated
        assertEquals("Map should contain 2 entries before clear", 2, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertTrue("Map should contain key 'one'", map.containsKey("one"));
        assertTrue("Map should contain key 'two'", map.containsKey("two"));

        // Perform clear
        map.clear();

        // Verify the map is now empty
        assertEquals("Map should contain 0 entries after clear", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertFalse("Map should not contain key 'one' after clear", map.containsKey("one"));
        assertFalse("Map should not contain key 'two' after clear", map.containsKey("two"));

        // -----------------------------------------------------------------
        // 2. Sealed map – clear should be prohibited and throw IllegalStateException.
        // -----------------------------------------------------------------
        map.put("alpha", 10);
        map.put("beta", 20);
        map.seal(); // make the map immutable

        try {
            map.clear();
            fail("Expected IllegalStateException when clearing a sealed SealableMap");
        } catch (IllegalStateException e) {
            // Expected path – verify the message mentions sealing (implementation‑specific)
            assertThat(e.getMessage(), Matchers.containsString("sealed"));
        }

        // Ensure the map still contains the original entries after the failed clear
        assertEquals("Sealed map should still contain 2 entries after failed clear", 2, map.size());
        assertTrue(map.containsKey("alpha"));
        assertTrue(map.containsKey("beta"));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SealableMap#clear()} method.
 */
public class SealableMap_clear_15_SBTest {

    @Test
    public void testClear() {
        // ----- Normal (un‑sealed) behavior -----
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Map should contain two entries before clear()", 2, map.size());

        // clear should empty the map without throwing
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());

        // ----- Sealed behavior -----
        SealableMap<String, Integer> sealedMap = new SealableMap<>();
        sealedMap.put("alpha", 10);
        // Seal the map – the public API for sealing is `seal()`
        sealedMap.seal();

        // clear on a sealed map must throw an exception (IllegalStateException is used by SealableMap)
        try {
            sealedMap.clear();
            fail("Expected an IllegalStateException when clearing a sealed map");
        } catch (Exception e) {
            assertThat("Exception type when clearing a sealed map",
                    e, Matchers.instanceOf(IllegalStateException.class));
        }
    }
}

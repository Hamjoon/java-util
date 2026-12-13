package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#containsKey(Object)}.
 */
public class AbstractConcurrentNullSafeMap_containsKey_7_SBTest {

    @Test
    public void testContainsKey() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>(
                new ConcurrentHashMap<>()) {
            // No additional behaviour required – the abstract class already provides all needed logic.
        };

        // Normal (non‑null) key handling
        map.put("alpha", 1);
        map.put("beta", 2);
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Map should contain key \"beta\"", map.containsKey("beta"));
        assertFalse("Map should not contain unknown key \"gamma\"", map.containsKey("gamma"));

        // Null‑key handling – the map is null‑safe, so a null key is allowed.
        map.put(null, 99);
        assertTrue("Map should contain the null key after insertion", map.containsKey(null));

        // Ensure that a different key is still reported as absent.
        assertFalse("Map should not contain key \"delta\" which was never added", map.containsKey("delta"));
    }
}

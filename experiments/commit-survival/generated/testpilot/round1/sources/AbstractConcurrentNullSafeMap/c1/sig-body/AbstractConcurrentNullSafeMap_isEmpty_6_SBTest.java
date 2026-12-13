package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_isEmpty_6_SBTest {

    @Test
    public void testIsEmpty() {
        // Use a concrete implementation of AbstractConcurrentNullSafeMap
        ConcurrentNullSafeHashMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // freshly created map must be empty
        assertTrue("A newly created map should be empty", map.isEmpty());

        // after adding an entry the map must report non‑empty
        map.put("one", 1);
        assertFalse("Map with one entry should not be empty", map.isEmpty());

        // removing the entry restores the empty state
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());
    }
}

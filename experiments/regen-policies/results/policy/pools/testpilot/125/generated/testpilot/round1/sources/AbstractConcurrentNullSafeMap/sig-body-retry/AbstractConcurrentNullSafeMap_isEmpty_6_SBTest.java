package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#isEmpty()}.
 */
public class AbstractConcurrentNullSafeMap_isEmpty_6_SBTest {

    /**
     * Simple concrete implementation of the abstract map that simply forwards
     * all operations to a {@link ConcurrentHashMap}. This allows us to test the
     * behaviour of {@code isEmpty()} without depending on any other internal
     * details of the abstract class.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        @SuppressWarnings("unchecked")
        public TestMap() {
            // The abstract class constructor expects a {@code ConcurrentMap<Object,Object>}.
            // Cast the concrete map to the raw type to satisfy the signature.
            super((ConcurrentMap) new ConcurrentHashMap<String, Integer>());
        }
    }

    @Test
    public void testIsEmpty() {
        TestMap map = new TestMap();

        // Initially the map should be empty.
        assertTrue("Map should be empty right after construction", map.isEmpty());

        // After adding an entry it must report non‑empty.
        map.put("one", 1);
        assertFalse("Map should not be empty after a put()", map.isEmpty());

        // Removing the entry should bring the map back to the empty state.
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());
    }
}

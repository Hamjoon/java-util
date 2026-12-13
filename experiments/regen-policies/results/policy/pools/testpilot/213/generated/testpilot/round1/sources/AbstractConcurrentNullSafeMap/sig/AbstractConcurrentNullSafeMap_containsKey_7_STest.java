package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#containsKey(Object)}.
 */
public class AbstractConcurrentNullSafeMap_containsKey_7_STest {

    /**
     * Simple concrete implementation of the abstract class that uses a
     * {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        public TestMap() {
            super();
        }

        @Override
        protected java.util.concurrent.ConcurrentMap<Object, Object> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testContainsKey() {
        TestMap map = new TestMap();

        // ordinary key handling
        map.put("alpha", 1);
        assertTrue("Map should report containing key \"alpha\" after put", map.containsKey("alpha"));
        assertFalse("Map should not report containing absent key \"beta\"", map.containsKey("beta"));

        // null‑key handling (the class is null‑safe, so null keys are allowed)
        map.put(null, 0);
        assertTrue("Map should report containing null key after insertion", map.containsKey(null));

        // removal of null key
        map.remove(null);
        assertFalse("Map should not report containing null key after removal", map.containsKey(null));
    }
}

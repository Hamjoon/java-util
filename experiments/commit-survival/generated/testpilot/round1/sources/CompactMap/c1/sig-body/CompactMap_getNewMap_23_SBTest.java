package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.TreeMap;

/**
 * Tests the protected {@code getNewMap(int)} method of {@link CompactMap}.
 * The test uses two concrete subclasses that expose the protected method
 * and provide different implementations of {@code getNewMap()} to trigger
 * both the successful reflective construction path and the fallback path.
 */
public class CompactMap_getNewMap_23_SBTest {

    /** A map implementation that has a constructor accepting an int capacity. */
    private static class CustomMap<K, V> extends HashMap<K, V> {
        CustomMap() { super(); }
        CustomMap(int capacity) { super(capacity); }
    }

    /** CompactMap subclass that returns {@link CustomMap} from {@code getNewMap()}. */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        @Override
        protected Map<Object, Object> getNewMap() {
            return new CustomMap<>();
        }

        /** Exposes the protected getNewMap(int) for testing. */
        public Map<Object, Object> exposeGetNewMap(int size) {
            return super.getNewMap(size);
        }
    }

    /** CompactMap subclass that returns a {@link TreeMap} (no int‑ctor) from {@code getNewMap()}. */
    private static class FallbackCompactMap extends CompactMap<Object, Object> {
        @Override
        protected Map<Object, Object> getNewMap() {
            return new TreeMap<>();
        }

        /** Exposes the protected getNewMap(int) for testing. */
        public Map<Object, Object> exposeGetNewMap(int size) {
            return super.getNewMap(size);
        }
    }

    @Test
    public void testGetNewMap() {
        // ---- Scenario 1: underlying map class has an int‑capacity constructor ----
        TestCompactMap withCtor = new TestCompactMap();
        Map<Object, Object> map1 = withCtor.exposeGetNewMap(16);
        assertNotNull("Map should not be null", map1);
        assertTrue("Map should be an instance of CustomMap", map1 instanceof CustomMap);
        // The map should be empty initially
        assertTrue("New map should be empty", map1.isEmpty());

        // ---- Scenario 2: underlying map class lacks an int‑capacity constructor (fallback) ----
        FallbackCompactMap withoutCtor = new FallbackCompactMap();
        Map<Object, Object> map2 = withoutCtor.exposeGetNewMap(16);
        assertNotNull("Map should not be null", map2);
        assertTrue("Map should be an instance of TreeMap", map2 instanceof TreeMap);
        // Ensure we did not accidentally get a CustomMap
        assertFalse("Map should not be a CustomMap", map2 instanceof CustomMap);
        assertTrue("New map should be empty", map2.isEmpty());
    }
}

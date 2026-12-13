package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link AbstractConcurrentNullSafeMap#equals(Object)}.
 * <p>
 * The original test referenced {@code ConcurrentNullSafeHashMap}, which does not exist in the
 * current source tree.  To keep the test self‑contained and still exercise the {@code equals}
 * implementation of {@code AbstractConcurrentNullSafeMap}, we introduce a tiny concrete
 * subclass that simply inherits the behaviour of the abstract class.
 */
public class AbstractConcurrentNullSafeMap_equals_25_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * used only for testing purposes.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        // The abstract class provides a no‑arg constructor; if it does not,
        // this class can be expanded to call an appropriate super‑constructor.
    }

    @Test
    public void testEquals() {
        // Create two maps with identical contents
        AbstractConcurrentNullSafeMap<String, Integer> map1 = new TestMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        AbstractConcurrentNullSafeMap<String, Integer> map2 = new TestMap<>();
        map2.put("a", 1);
        map2.put("b", 2);

        // Equality with same content
        assertTrue("Maps with identical entries should be equal", map1.equals(map2));
        assertTrue("Symmetric equality should hold", map2.equals(map1));

        // Equality with itself
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // Equality with different content
        AbstractConcurrentNullSafeMap<String, Integer> map3 = new TestMap<>();
        map3.put("a", 1);
        assertFalse("Maps with different entries should not be equal", map1.equals(map3));

        // Equality with null
        assertFalse("Map should not be equal to null", map1.equals(null));

        // Equality with an object of a different type
        assertFalse("Map should not be equal to an object of another class", map1.equals("some string"));
    }
}

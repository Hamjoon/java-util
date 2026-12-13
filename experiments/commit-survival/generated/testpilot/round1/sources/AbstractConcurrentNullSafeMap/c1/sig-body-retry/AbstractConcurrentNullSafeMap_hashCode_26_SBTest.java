package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test that the {@code hashCode()} implementation of {@link AbstractConcurrentNullSafeMap}
 * correctly sums the XOR of each entry's key hash and value hash, treating {@code null}
 * keys or values as having a hash of {@code 0}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SBTest {

    /**
     * A minimal concrete subclass of {@link AbstractConcurrentNullSafeMap} used only for testing.
     * The abstract class does not declare any abstract methods, so the subclass can be empty
     * apart from providing a public no‑arg constructor.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestMap() {
            super();               // invoke the protected constructor of the abstract class
        }
    }

    @Test
    public void testHashCode() {
        // Arrange: create a concrete implementation of AbstractConcurrentNullSafeMap
        TestMap<String, Integer> map = new TestMap<>();

        // Populate the map with a mix of normal, null‑key and null‑value entries
        map.put("a", 1);          // regular entry
        map.put(null, 2);         // null key, non‑null value
        map.put("b", null);       // non‑null key, null value

        // Compute the expected hash code using the same algorithm as AbstractConcurrentNullSafeMap#hashCode()
        int expected = 0;
        // entry ("a",1)
        expected += ("a".hashCode()) ^ (Integer.valueOf(1).hashCode());
        // entry (null,2)
        expected += 0 ^ (Integer.valueOf(2).hashCode());
        // entry ("b",null)
        expected += ("b".hashCode()) ^ 0;

        // Act: obtain the actual hash code from the map
        int actual = map.hashCode();

        // Assert: the computed hash matches the map's hashCode implementation
        assertEquals("Hash code should match the sum of keyHash ^ valueHash for each entry",
                     expected, actual);
    }
}

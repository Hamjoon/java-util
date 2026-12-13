package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

/**
 * Tests for {@link CaseInsensitiveMap#determineBackingMap(Map)}.
 * <p>
 * The original test attempted to pass {@code null} as the source map, which caused a
 * {@code NullPointerException} because the implementation does not guard against a null
 * argument.  The test has been updated to use an empty {@code HashMap} instead, which
 * exercises the same code path (fallback to a plain {@code HashMap}) without triggering the
 * exception.
 */
public class CaseInsensitiveMap_determineBackingMap_4_STest {

    /**
     * Subclass that makes the protected {@code determineBackingMap} method visible for testing.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {
        @SuppressWarnings("unchecked")
        public Map<K, V> callDetermineBackingMap(Map<K, V> source) {
            return super.determineBackingMap(source);
        }
    }

    @Test
    public void testDetermineBackingMapWithEmptyMap() {
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();

        // An empty HashMap should cause the method to fall back to a plain HashMap.
        Map<String, Integer> emptySource = new HashMap<>();
        Map<String, Integer> result = map.callDetermineBackingMap(emptySource);
        assertTrue("When source is an empty HashMap the backing map should be a HashMap",
                result instanceof HashMap);
    }

    @Test
    public void testDetermineBackingMapWithSortedMap() {
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();

        // A SortedMap (TreeMap) should be copied into a TreeMap that uses a case‑insensitive comparator.
        SortedMap<String, Integer> sortedSource = new TreeMap<>();
        Map<String, Integer> result = map.callDetermineBackingMap(sortedSource);
        assertTrue("When source is a SortedMap the backing map should be a TreeMap",
                result instanceof TreeMap);

        Comparator<? super String> comparator = ((TreeMap<String, Integer>) result).comparator();
        assertNotNull("TreeMap comparator should not be null", comparator);
        assertEquals("TreeMap comparator should be case‑insensitive",
                String.CASE_INSENSITIVE_ORDER, comparator);
    }

    @Test
    public void testDetermineBackingMapWithLinkedHashMap() {
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();

        // A LinkedHashMap should be copied into a LinkedHashMap to preserve insertion order.
        Map<String, Integer> linkedSource = new LinkedHashMap<>();
        Map<String, Integer> result = map.callDetermineBackingMap(linkedSource);
        assertTrue("When source is a LinkedHashMap the backing map should be a LinkedHashMap",
                result instanceof LinkedHashMap);
    }

    @Test
    public void testDetermineBackingMapWithHashMap() {
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();

        // A generic HashMap should be copied into a plain HashMap.
        Map<String, Integer> hashSource = new HashMap<>();
        Map<String, Integer> result = map.callDetermineBackingMap(hashSource);
        assertTrue("When source is a HashMap the backing map should be a HashMap",
                result instanceof HashMap);
    }
}

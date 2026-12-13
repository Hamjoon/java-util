package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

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
    public void testDetermineBackingMap() {
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();

        // 1. source == null  → should fall back to a plain HashMap
        Map<String, Integer> resultNull = map.callDetermineBackingMap(null);
        assertTrue("When source is null the backing map should be a HashMap",
                resultNull instanceof HashMap);

        // 2. source is a SortedMap (TreeMap) → should return a TreeMap with a case‑insensitive comparator
        SortedMap<String, Integer> sortedSource = new TreeMap<>();
        Map<String, Integer> resultSorted = map.callDetermineBackingMap(sortedSource);
        assertTrue("When source is a SortedMap the backing map should be a TreeMap",
                resultSorted instanceof TreeMap);
        // Verify the comparator is case‑insensitive (String.CASE_INSENSITIVE_ORDER)
        Comparator<? super String> comparator = ((TreeMap<String, Integer>) resultSorted).comparator();
        assertNotNull("TreeMap comparator should not be null", comparator);
        assertEquals("TreeMap comparator should be case‑insensitive",
                String.CASE_INSENSITIVE_ORDER, comparator);

        // 3. source is a LinkedHashMap → should preserve insertion order, i.e., return a LinkedHashMap
        Map<String, Integer> linkedSource = new LinkedHashMap<>();
        Map<String, Integer> resultLinked = map.callDetermineBackingMap(linkedSource);
        assertTrue("When source is a LinkedHashMap the backing map should be a LinkedHashMap",
                resultLinked instanceof LinkedHashMap);

        // 4. source is a generic HashMap → should return a plain HashMap
        Map<String, Integer> hashSource = new HashMap<>();
        Map<String, Integer> resultHash = map.callDetermineBackingMap(hashSource);
        assertTrue("When source is a HashMap the backing map should be a HashMap",
                resultHash instanceof HashMap);
    }
}

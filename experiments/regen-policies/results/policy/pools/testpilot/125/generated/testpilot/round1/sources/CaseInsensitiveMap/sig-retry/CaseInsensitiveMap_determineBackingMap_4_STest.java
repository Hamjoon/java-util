package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveMap_determineBackingMap_4_STest {

    /**
     * Subclass that exposes the protected {@code determineBackingMap} method for testing.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {
        public Map<K, V> callDetermineBackingMap(Map<K, V> source) {
            return super.determineBackingMap(source);
        }
    }

    @Test
    public void testDetermineBackingMap_nullSource() {
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();

        // The implementation does not accept a null source – it should throw NPE.
        assertThrows(NullPointerException.class,
                () -> map.callDetermineBackingMap(null));
    }

    @Test
    public void testDetermineBackingMap_hashMapSource() {
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();

        // source is a regular HashMap → should return a LinkedHashMap containing the same entries
        Map<String, Integer> hashSource = new HashMap<>();
        hashSource.put("One", 1);
        hashSource.put("Two", 2);
        Map<String, Integer> resultHash = map.callDetermineBackingMap(hashSource);
        assertNotNull("Result should not be null for HashMap source", resultHash);
        assertTrue("Result should be a LinkedHashMap for HashMap source",
                resultHash instanceof LinkedHashMap);
        assertEquals("Resulting map should contain the same entries as the source",
                hashSource, resultHash);
    }

    @Test
    public void testDetermineBackingMap_treeMapSource() {
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();

        // source is a TreeMap (SortedMap) → should return a TreeMap with a case‑insensitive comparator
        TreeMap<String, Integer> treeSource = new TreeMap<>();
        treeSource.put("a", 10);
        treeSource.put("b", 20);
        Map<String, Integer> resultTree = map.callDetermineBackingMap(treeSource);
        assertNotNull("Result should not be null for TreeMap source", resultTree);
        assertTrue("Result should be a TreeMap for TreeMap source",
                resultTree instanceof TreeMap);
        // Verify that the comparator is case‑insensitive (String.CASE_INSENSITIVE_ORDER)
        Comparator<? super String> comparator = ((TreeMap<String, Integer>) resultTree).comparator();
        assertNotNull("TreeMap should have a comparator", comparator);
        assertEquals("Comparator should treat keys case‑insensitively",
                0, comparator.compare("A", "a"));
        // Ensure the entries are present
        assertEquals("Resulting TreeMap should contain the same entries as the source",
                treeSource, resultTree);
    }
}

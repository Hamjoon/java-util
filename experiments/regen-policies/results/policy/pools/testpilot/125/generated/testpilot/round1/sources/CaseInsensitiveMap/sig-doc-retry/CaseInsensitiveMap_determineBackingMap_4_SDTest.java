package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveMap_determineBackingMap_4_SDTest {

    /**
     * Subclass that makes the protected {@code determineBackingMap} method visible for testing.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {
        public Map<K, V> exposeDetermineBackingMap(Map<K, V> source) {
            return super.determineBackingMap(source);
        }
    }

    @Test
    public void testDetermineBackingMap() {
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();

        // 1. Regular HashMap – should return a plain HashMap with the same entries,
        //    but keys are stored in lower‑case because the map is case‑insensitive.
        Map<String, Integer> hashSource = new HashMap<>();
        hashSource.put("One", 1);
        hashSource.put("Two", 2);
        Map<String, Integer> hashResult = map.exposeDetermineBackingMap(hashSource);
        assertTrue("Result should be a HashMap", hashResult instanceof HashMap);
        assertEquals("Result should contain the same size as source", hashSource.size(), hashResult.size());
        // Keys are normalised to lower case.
        assertEquals(Integer.valueOf(1), hashResult.get("one"));
        assertEquals(Integer.valueOf(2), hashResult.get("two"));

        // 2. TreeMap – should return a TreeMap preserving the natural ordering.
        //    The keys are also normalised to lower case, which does not affect ordering for
        //    the simple lower‑case strings used here.
        Map<String, Integer> treeSource = new TreeMap<>();
        treeSource.put("b", 2);
        treeSource.put("a", 1);
        Map<String, Integer> treeResult = map.exposeDetermineBackingMap(treeSource);
        assertTrue("Result should be a TreeMap", treeResult instanceof TreeMap);
        // Verify ordering by iterating the entry set.
        Iterator<String> it = treeResult.keySet().iterator();
        assertEquals("First key should be 'a' (natural order)", "a", it.next());
        assertEquals("Second key should be 'b'", "b", it.next());

        // 3. IdentityHashMap – should throw IllegalArgumentException.
        Map<String, Integer> identitySource = new IdentityHashMap<>();
        identitySource.put("x", 10);
        try {
            map.exposeDetermineBackingMap(identitySource);
            fail("Expected IllegalArgumentException for IdentityHashMap source");
        } catch (IllegalArgumentException e) {
            // Expected exception – optionally verify message contains class name.
            assertTrue(e.getMessage().contains("IdentityHashMap"));
        }
    }
}

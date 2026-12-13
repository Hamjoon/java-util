package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#equals(Object)}.
 */
public class AbstractConcurrentNullSafeMap_equals_25_SBUTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * used only for testing purposes.
     */
    private static class SimpleMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        /**
         * Creates an empty {@code SimpleMap} backed by a {@link ConcurrentHashMap}.
         */
        SimpleMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testEquals() {
        // --- equal maps (same entries, including a null value) -----------------
        SimpleMap<String, Integer> map1 = new SimpleMap<>();
        map1.put("a", 1);
        map1.put("b", null);

        SimpleMap<String, Integer> map2 = new SimpleMap<>();
        map2.put("a", 1);
        map2.put("b", null);

        assertTrue("Maps with identical entries should be equal", map1.equals(map2));
        assertTrue("Equality should be symmetric", map2.equals(map1));

        // --- same reference ------------------------------------------------------
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // --- different size -------------------------------------------------------
        SimpleMap<String, Integer> map3 = new SimpleMap<>();
        map3.put("a", 1); // only one entry
        assertFalse("Maps with different sizes must not be equal", map1.equals(map3));

        // --- missing key -----------------------------------------------------------
        SimpleMap<String, Integer> map4 = new SimpleMap<>();
        map4.put("a", 1);
        map4.put("c", 2); // different key
        assertFalse("Maps missing a key present in the other must not be equal", map1.equals(map4));

        // --- different value -------------------------------------------------------
        SimpleMap<String, Integer> map5 = new SimpleMap<>();
        map5.put("a", 2); // value differs
        map5.put("b", null);
        assertFalse("Maps with a differing value must not be equal", map1.equals(map5));

        // --- non‑Map object --------------------------------------------------------
        assertFalse("Map must not be equal to an object of another type", map1.equals("not a map"));

        // --- equality against a standard HashMap ---------------------------------
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", null);
        assertTrue("AbstractConcurrentNullSafeMap should be equal to a standard Map with the same entries",
                map1.equals(hashMap));

        // --- ensure that the implementation respects null‑safe key/value handling ---
        SimpleMap<String, Integer> mapWithNullKey = new SimpleMap<>();
        mapWithNullKey.put(null, 5);
        SimpleMap<String, Integer> mapWithNullKeyCopy = new SimpleMap<>();
        mapWithNullKeyCopy.put(null, 5);
        assertTrue("Maps containing a null key should compare equal when values match",
                mapWithNullKey.equals(mapWithNullKeyCopy));

        // --- map vs. map containing same null key but different value ---------------
        SimpleMap<String, Integer> mapWithNullKeyDiff = new SimpleMap<>();
        mapWithNullKeyDiff.put(null, 6);
        assertFalse("Maps with the same null key but different values must not be equal",
                mapWithNullKey.equals(mapWithNullKeyDiff));
    }
}

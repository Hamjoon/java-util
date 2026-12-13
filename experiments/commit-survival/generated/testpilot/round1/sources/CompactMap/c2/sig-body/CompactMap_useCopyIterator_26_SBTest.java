package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Tests for the protected {@code useCopyIterator()} method of {@link CompactMap}.
 */
public class CompactMap_useCopyIterator_26_SBTest {

    /**
     * Simple subclass that allows us to inject a specific {@code Map} instance
     * returned by {@code getNewMap()} and to expose {@code useCopyIterator()} for testing.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        private final Map<Object, Object> mapToReturn;

        TestCompactMap(Map<Object, Object> mapToReturn) {
            this.mapToReturn = mapToReturn;
        }

        @Override
        protected Map<Object, Object> getNewMap() {
            return mapToReturn;
        }

        /** Expose the protected method for the test. */
        boolean callUseCopyIterator() {
            return useCopyIterator();
        }
    }

    @Test
    public void testUseCopyIterator() {
        // 1. Direct SortedMap (TreeMap) – should return true
        Map<Object, Object> treeMap = new TreeMap<>();
        TestCompactMap sortedMapInstance = new TestCompactMap(treeMap);
        assertTrue("useCopyIterator should be true for a direct SortedMap", sortedMapInstance.callUseCopyIterator());

        // 2. Direct non‑SortedMap (HashMap) – should return false
        Map<Object, Object> hashMap = new HashMap<>();
        TestCompactMap nonSortedInstance = new TestCompactMap(hashMap);
        assertFalse("useCopyIterator should be false for a non‑SortedMap", nonSortedInstance.callUseCopyIterator());

        // 3. CaseInsensitiveMap wrapping a SortedMap – should return true
        CaseInsensitiveMap<Object, Object> ciSorted = new CaseInsensitiveMap<>(new TreeMap<>());
        TestCompactMap ciSortedInstance = new TestCompactMap(ciSorted);
        assertTrue("useCopyIterator should be true when wrapped map is a SortedMap", ciSortedInstance.callUseCopyIterator());

        // 4. CaseInsensitiveMap wrapping a non‑SortedMap – should return false
        CaseInsensitiveMap<Object, Object> ciNonSorted = new CaseInsensitiveMap<>(new HashMap<>());
        TestCompactMap ciNonSortedInstance = new TestCompactMap(ciNonSorted);
        assertFalse("useCopyIterator should be false when wrapped map is not a SortedMap", ciNonSortedInstance.callUseCopyIterator());
    }
}

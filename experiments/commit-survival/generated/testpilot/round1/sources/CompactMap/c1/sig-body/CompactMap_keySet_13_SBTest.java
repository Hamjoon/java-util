package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactMap_keySet_13_SBTest {

    // Subclass to control the iterator type used by keySet()
    private static class TestMap extends CompactMap<String, Integer> {
        private final boolean copyIter;

        TestMap(boolean copyIter) {
            this.copyIter = copyIter;
        }

        @Override
        protected boolean useCopyIterator() {
            return copyIter;
        }
    }

    @Test
    public void testKeySet() {
        // ----- basic keySet functionality -----
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        Set<String> ks = map.keySet();

        // size & contains
        assertEquals(3, ks.size());
        assertTrue(ks.contains("a"));
        assertTrue(ks.contains("b"));
        assertFalse(ks.contains("z"));

        // remove a single key
        assertTrue(ks.remove("a"));
        assertFalse(map.containsKey("a"));
        assertEquals(2, ks.size());

        // removeAll with a collection that contains existing and non‑existing keys
        List<String> toRemove = Arrays.asList("b", "nonexistent");
        assertTrue(ks.removeAll(toRemove));
        assertFalse(map.containsKey("b"));
        assertEquals(1, ks.size());

        // retainAll – keep only the specified keys
        map.put("x", 10);
        map.put("y", 20);
        Set<String> ks2 = map.keySet();
        assertTrue(ks2.retainAll(Arrays.asList("x"))); // should keep only "x"
        assertTrue(map.containsKey("x"));
        assertFalse(map.containsKey("y"));
        assertEquals(1, ks2.size());

        // clear
        ks2.clear();
        assertTrue(map.isEmpty());

        // ----- iterator selection (copy vs compact) -----
        // Force copy iterator
        TestMap copyIterMap = new TestMap(true);
        copyIterMap.put("p", 100);
        copyIterMap.put("q", 200);
        Iterator<String> copyIter = copyIterMap.keySet().iterator();
        // The iterator should be an instance of the inner class CopyKeyIterator.
        // We cannot reference the class directly, but we can check its name contains "Copy".
        assertTrue(copyIter.getClass().getSimpleName().contains("Copy"));

        // Force compact iterator
        TestMap compactIterMap = new TestMap(false);
        compactIterMap.put("m", 1);
        compactIterMap.put("n", 2);
        Iterator<String> compactIter = compactIterMap.keySet().iterator();
        // The iterator should be an instance of the inner class CompactKeyIterator.
        assertTrue(compactIter.getClass().getSimpleName().contains("Compact"));
    }
}

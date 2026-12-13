package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Tests the {@code values()} view of {@link CompactMap}.
 */
public class CompactMap_values_14_SBTest {

    // Subclass that forces the copy‑iterator path.
    private static class CopyIterMap<K, V> extends CompactMap<K, V> {
        @Override
        protected boolean useCopyIterator() {
            return true;
        }
    }

    // Subclass that forces the normal iterator path.
    private static class NormalIterMap<K, V> extends CompactMap<K, V> {
        @Override
        protected boolean useCopyIterator() {
            return false;
        }
    }

    @Test
    public void testValues() {
        // ---- Test the copy‑iterator branch ----
        CopyIterMap<Integer, String> copyMap = new CopyIterMap<>();
        copyMap.put(1, "one");
        copyMap.put(2, "two");
        copyMap.put(3, "three");

        Collection<String> copyValues = copyMap.values();

        // The collection size must reflect the map size.
        assertEquals(3, copyValues.size());

        // The iterator returned should be a CopyValueIterator.
        Iterator<String> copyIter = copyValues.iterator();
        assertThat(copyIter.getClass().getSimpleName(),
                Matchers.containsString("CopyValueIterator"));

        // The iterator must traverse all values.
        List<String> copyCollected = new ArrayList<>();
        while (copyIter.hasNext()) {
            copyCollected.add(copyIter.next());
        }
        assertTrue(copyCollected.containsAll(Arrays.asList("one", "two", "three")));

        // Clearing the values view must clear the underlying map.
        copyValues.clear();
        assertTrue(copyMap.isEmpty());

        // ---- Test the normal (non‑copy) iterator branch ----
        NormalIterMap<Integer, String> normalMap = new NormalIterMap<>();
        normalMap.put(10, "ten");
        normalMap.put(20, "twenty");

        Collection<String> normalValues = normalMap.values();

        // Size reflects map size.
        assertEquals(2, normalValues.size());

        // The iterator returned should be a CompactValueIterator.
        Iterator<String> normalIter = normalValues.iterator();
        assertThat(normalIter.getClass().getSimpleName(),
                Matchers.containsString("CompactValueIterator"));

        // Verify iteration yields the correct values.
        List<String> normalCollected = new ArrayList<>();
        while (normalIter.hasNext()) {
            normalCollected.add(normalIter.next());
        }
        assertTrue(normalCollected.containsAll(Arrays.asList("ten", "twenty")));

        // Modifying the map after obtaining the view must be visible through the view.
        normalMap.put(30, "thirty");
        assertEquals(3, normalValues.size());
        assertTrue(normalValues.contains("thirty"));
    }
}

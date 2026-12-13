package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#keySet()}.
 */
public class ConcurrentNavigableMapNullSafe_keySet_27_SBTest {

    @Test
    public void testKeySet() {
        // Arrange: create a null‑safe concurrent navigable map and populate it.
        ConcurrentNavigableMapNullSafe<String, Integer> safeMap =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<String, Integer>());

        safeMap.put("a", 1);
        safeMap.put("b", 2);

        // Act: obtain the key set view.
        NavigableSet<String> keySet = safeMap.keySet();

        // Assert: the key set contains the expected keys (order‑independent check).
        assertThat(keySet, Matchers.containsInAnyOrder("a", "b"));

        // Assert: the set is a proper NavigableSet – first() should return the lowest key.
        assertEquals("a", keySet.first());

        // Mutate via the key set: remove a key and verify the map reflects the change.
        assertTrue(keySet.remove("a"));
        assertFalse(safeMap.containsKey("a"));
        assertEquals(1, safeMap.size());

        // Verify the view is live: adding a new entry to the map appears in the key set.
        safeMap.put("c", 3);
        assertTrue(keySet.contains("c"));
        assertEquals(2, keySet.size());

        // Finally, ensure the remaining keys are still correct and ordered.
        assertEquals("b", keySet.first());
        assertEquals("c", keySet.last());
    }
}

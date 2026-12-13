package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#remove(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_remove_23_SBTest {

    @Test
    public void testRemove() {
        // Create a backing ConcurrentSkipListSet (which does not allow nulls)
        NavigableSet<String> backingSet = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Populate the set with a regular element and a null element
        assertTrue(set.add("alpha"));
        assertTrue(set.add(null));

        // Verify both elements are present
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains(null));

        // Remove a present non‑null element
        boolean removedAlpha = set.remove("alpha");
        assertTrue("Removing existing element should return true", removedAlpha);
        assertFalse("Element should no longer be present after removal", set.contains("alpha"));

        // Attempt to remove a non‑existent element
        boolean removedBeta = set.remove("beta");
        assertFalse("Removing absent element should return false", removedBeta);

        // Remove the null element
        boolean removedNull = set.remove(null);
        assertTrue("Removing existing null should return true", removedNull);
        assertFalse("Null should no longer be present after removal", set.contains(null));

        // The backing set should now be empty
        assertTrue("Backing set should be empty after all removals", backingSet.isEmpty());
    }
}

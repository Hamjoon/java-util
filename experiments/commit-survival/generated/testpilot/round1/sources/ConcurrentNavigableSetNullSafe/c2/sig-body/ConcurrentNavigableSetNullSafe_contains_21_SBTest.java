package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#contains(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_contains_21_SBTest {

    @Test
    public void testContains() {
        // Create a backing NavigableSet (TreeSet) and wrap it with the null‑safe implementation.
        NavigableSet<String> backingSet = new TreeSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Populate the set with a regular element and a null element.
        assertTrue("Adding a non‑null element should succeed", set.add("alpha"));
        assertTrue("Adding a null element should succeed", set.add(null));

        // Positive cases: the set should report that it contains the elements we added.
        assertTrue("Set should contain the previously added non‑null element", set.contains("alpha"));
        assertTrue("Set should contain the previously added null element", set.contains(null));

        // Negative cases: the set should not contain elements that were never added.
        assertFalse("Set should not contain an unrelated non‑null element", set.contains("beta"));
        assertFalse("Set should not contain null when it has not been added (different instance)", 
                    new ConcurrentNavigableSetNullSafe<>(new TreeSet<>()).contains(null));
    }
}

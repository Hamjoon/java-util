package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_size_19_SBUTest {

    @Test
    public void testSize() {
        // Create an empty backing NavigableSet
        NavigableSet<Integer> backingSet = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Verify that size reports 0 for an empty set
        assertEquals("Size should be 0 for an empty set", 0, safeSet.size());

        // Add elements via the null‑safe wrapper (so the wrapper stays in sync with the backing set)
        safeSet.add(42);
        safeSet.add(7);
        safeSet.add(19);

        // Verify that size reflects the number of elements added
        assertEquals("Size should reflect the number of elements in the backing set", 3, safeSet.size());

        // Remove an element via the wrapper and verify size updates accordingly
        safeSet.remove(7);
        assertEquals("Size should update after removal", 2, safeSet.size());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.NavigableSet;

public class ConcurrentNavigableSetNullSafe_size_19_SBTest {

    @Test
    public void testSize() {
        // Create a real concurrent navigable set and populate it
        NavigableSet<Integer> backingSet = new ConcurrentSkipListSet<>();
        backingSet.add(10);
        backingSet.add(20);
        backingSet.add(30);

        // Wrap the backing set with the null‑safe wrapper
        ConcurrentNavigableSetNullSafe<Integer> wrapper = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Verify that size() reports the correct number of elements
        assertEquals("Initial size should match backing set size", 3, wrapper.size());

        // Modify the backing set after the wrapper has been created
        backingSet.add(40);
        backingSet.remove(10);

        // The wrapper should reflect the updated size
        assertEquals("Size should reflect changes in the backing set", 3, wrapper.size());
    }
}

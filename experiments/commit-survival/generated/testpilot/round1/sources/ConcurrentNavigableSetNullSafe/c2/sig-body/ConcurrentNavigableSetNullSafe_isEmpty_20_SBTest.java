package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

public class ConcurrentNavigableSetNullSafe_isEmpty_20_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty NavigableSet and wrap it
        NavigableSet<String> backingSet = new TreeSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // The wrapper should report empty when the backing set is empty
        assertTrue("Wrapper should be empty when backing set is empty", set.isEmpty());

        // Add an element via the wrapper
        set.add("element");

        // Now the wrapper should report non‑empty
        assertFalse("Wrapper should not be empty after adding an element", set.isEmpty());
    }
}

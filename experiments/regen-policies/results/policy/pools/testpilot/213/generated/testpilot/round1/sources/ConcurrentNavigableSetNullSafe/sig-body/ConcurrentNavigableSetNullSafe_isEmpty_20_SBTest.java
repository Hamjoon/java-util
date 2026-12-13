package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#isEmpty()}.
 */
public class ConcurrentNavigableSetNullSafe_isEmpty_20_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty underlying concurrent set
        ConcurrentSkipListSet<String> backingSet = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // The wrapper should report empty when the backing set is empty
        assertTrue("Set should be empty initially", set.isEmpty());

        // Add an element via the wrapper (it delegates to the backing set)
        set.add("element");

        // Now the wrapper must report non‑empty
        assertFalse("Set should not be empty after adding an element", set.isEmpty());
    }
}

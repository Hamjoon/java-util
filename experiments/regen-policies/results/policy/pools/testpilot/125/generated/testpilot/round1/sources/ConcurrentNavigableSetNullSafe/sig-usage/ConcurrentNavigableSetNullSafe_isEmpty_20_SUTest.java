package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Tests the {@code isEmpty()} method of {@link ConcurrentNavigableSetNullSafe}.
 * The test verifies the method works correctly for a newly‑created set,
 * after adding elements, after removing elements, and after a clear operation.
 */
public class ConcurrentNavigableSetNullSafe_isEmpty_20_SUTest {

    @Test
    public void testIsEmpty() {
        // 1. A freshly created set must report empty.
        ConcurrentNavigableSetNullSafe set = new ConcurrentNavigableSetNullSafe();
        assertTrue("A newly created set should be empty", set.isEmpty());

        // 2. After adding a single element the set must no longer be empty.
        set.add("first");
        assertFalse("Set with one element should not be empty", set.isEmpty());

        // 3. Removing that element returns the set to the empty state.
        set.remove("first");
        assertTrue("Set after removing its only element should be empty", set.isEmpty());

        // 4. Adding several elements makes the set non‑empty.
        set.addAll(Arrays.asList("a", "b", "c"));
        assertFalse("Set with multiple elements should not be empty", set.isEmpty());

        // 5. clear() empties the set again.
        set.clear();
        assertTrue("Set after clear() should be empty", set.isEmpty());
    }
}

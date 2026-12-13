package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#contains(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_contains_21_STest {

    @Test
    public void testContains() {
        // Create a ConcurrentNavigableSetNullSafe wrapping a ConcurrentSkipListSet.
        ConcurrentNavigableSetNullSafe<Integer> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // 1. The set is empty – contains should return false for any element, including null.
        assertFalse("Empty set should not contain null", set.contains(null));
        assertFalse("Empty set should not contain 1", set.contains(1));

        // 2. Add a non‑null element and verify contains works for it.
        assertTrue("add(1) should succeed", set.add(1));
        assertTrue("Set should contain 1 after adding it", set.contains(1));
        assertFalse("Set should still not contain null", set.contains(null));

        // 3. Add a null element – the wrapper should handle it safely.
        assertTrue("add(null) should succeed", set.add(null));
        assertTrue("Set should now contain null", set.contains(null));

        // 4. Verify that contains returns false for an element that was never added.
        assertFalse("Set should not contain 2 (never added)", set.contains(2));

        // 5. Verify type safety – contains should return false for an object of a different type.
        assertFalse("Set should not contain a String when it holds Integers", set.contains("string"));
    }
}

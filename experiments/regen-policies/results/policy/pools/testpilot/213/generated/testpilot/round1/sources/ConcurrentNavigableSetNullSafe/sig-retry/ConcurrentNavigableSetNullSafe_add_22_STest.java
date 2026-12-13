package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#add(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_add_22_STest {

    @Test
    public void testAdd() {
        // Create a null‑safe navigable set backed by a real concurrent set.
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Adding a new, non‑null element should succeed and return true.
        assertTrue("First insertion of \"alpha\" should return true", set.add("alpha"));
        // The element must now be present.
        assertTrue("Set should contain \"alpha\" after insertion", set.contains("alpha"));

        // Adding the same element again must not change the set and must return false.
        assertFalse("Second insertion of the same element should return false", set.add("alpha"));
        // Still only one occurrence.
        assertEquals("Set size should be 1 after duplicate add", 1, set.size());

        // Adding a different non‑null element should succeed.
        assertTrue("Insertion of a different element should return true", set.add("beta"));
        assertTrue("Set should contain \"beta\" after insertion", set.contains("beta"));
        assertEquals("Set size should be 2 after two distinct adds", 2, set.size());

        // Adding null is ignored by the null‑safe wrapper: the method returns true
        // (as per current implementation) but the set remains unchanged.
        assertTrue("Adding null should return true (null‑safe wrapper ignores the element)", set.add(null));
        assertEquals("Set size should remain 2 after attempting to add null", 2, set.size());
        assertFalse("Set should not contain null", set.contains(null));
    }
}

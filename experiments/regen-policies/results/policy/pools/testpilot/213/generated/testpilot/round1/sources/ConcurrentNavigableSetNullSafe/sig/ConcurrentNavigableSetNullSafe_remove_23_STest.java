package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Arrays;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#remove(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_remove_23_STest {

    @Test
    public void testRemove() {
        // Prepare a backing concurrent navigable set with some elements.
        NavigableSet<String> backing = new ConcurrentSkipListSet<>(Arrays.asList("alpha", "beta", "gamma"));
        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<String> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // 1. Removing an existing element should succeed and return true.
        assertTrue("Existing element should be removed", safeSet.remove("beta"));
        assertFalse("Backing set must no longer contain the removed element", backing.contains("beta"));
        assertEquals("Size must be reduced by one", 2, safeSet.size());

        // 2. Removing a non‑existent element should return false and leave the set unchanged.
        assertFalse("Non‑existent element removal must return false", safeSet.remove("delta"));
        assertEquals("Size must stay the same after failed removal", 2, safeSet.size());

        // 3. Removing null must be a no‑op and return false (null‑safe behavior).
        // No exception should be thrown.
        assertFalse("Removing null must return false", safeSet.remove(null));
        assertEquals("Size must stay unchanged after null removal", 2, safeSet.size());
        // Verify the remaining elements are still present.
        assertTrue("Remaining element 'alpha' must still be present", safeSet.contains("alpha"));
        assertTrue("Remaining element 'gamma' must still be present", safeSet.contains("gamma"));
    }
}

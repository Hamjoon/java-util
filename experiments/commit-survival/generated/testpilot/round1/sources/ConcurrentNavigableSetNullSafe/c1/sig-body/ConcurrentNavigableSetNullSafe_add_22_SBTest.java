package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#add(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_add_22_SBTest {

    @Test
    public void testAdd() {
        // Create a real concurrent navigable set to back the null‑safe wrapper.
        NavigableSet<String> backingSet = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Adding a non‑null element should succeed the first time and return false the second time.
        assertTrue("First add of \"a\" should return true", set.add("a"));
        assertFalse("Second add of \"a\" should return false", set.add("a"));

        // Adding null should also succeed the first time and return false the second time.
        assertTrue("First add of null should return true", set.add(null));
        assertFalse("Second add of null should return false", set.add(null));

        // The set should now contain both the non‑null element and the null element.
        assertTrue("Set should contain \"a\"", set.contains("a"));
        assertTrue("Set should contain null", set.contains(null));

        // Verify the size reflects both entries.
        assertEquals("Set size should be 2 after adding \"a\" and null", 2, set.size());

        // Removing null should succeed and the set should no longer contain it.
        assertTrue("Removing null should return true", set.remove(null));
        assertFalse("Set should no longer contain null after removal", set.contains(null));
        assertEquals("Set size should be 1 after removing null", 1, set.size());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#add(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_add_22_SBTest {

    @Test
    public void testAdd() {
        // Create a null‑safe concurrent navigable set backed by a ConcurrentSkipListSet
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Adding a non‑null element for the first time should succeed
        assertTrue("First add of \"a\" should return true", set.add("a"));
        // Adding the same non‑null element again should return false (already present)
        assertFalse("Second add of \"a\" should return false", set.add("a"));

        // Adding null for the first time should succeed
        assertTrue("First add of null should return true", set.add(null));
        // Adding null again should return false (already present)
        assertFalse("Second add of null should return false", set.add(null));

        // Verify that both elements are present
        assertTrue("Set should contain \"a\"", set.contains("a"));
        assertTrue("Set should contain null", set.contains(null));

        // Verify the size reflects both distinct entries
        assertEquals("Set size should be 2", 2, set.size());
    }
}

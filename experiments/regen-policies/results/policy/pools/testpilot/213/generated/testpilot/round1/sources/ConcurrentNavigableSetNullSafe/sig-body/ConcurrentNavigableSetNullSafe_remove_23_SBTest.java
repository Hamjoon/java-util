package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#remove(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_remove_23_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a null‑safe navigable set backed by a ConcurrentSkipListSet
        ConcurrentSkipListSet<String> backingSet = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Populate with a non‑null element and a null element
        assertTrue(set.add("alpha"));
        assertTrue(set.add(null));

        // Act & Assert: remove an existing non‑null element
        assertTrue("Removing an existing element should return true", set.remove("alpha"));
        assertFalse("Element should no longer be present after removal", set.contains("alpha"));
        // Removing it again must return false
        assertFalse("Removing a non‑existent element should return false", set.remove("alpha"));

        // Act & Assert: remove the null element
        assertTrue("Removing an existing null should return true", set.remove(null));
        assertFalse("Null should no longer be present after removal", set.contains(null));
        // Removing null again must return false
        assertFalse("Removing a non‑existent null should return false", set.remove(null));
    }
}

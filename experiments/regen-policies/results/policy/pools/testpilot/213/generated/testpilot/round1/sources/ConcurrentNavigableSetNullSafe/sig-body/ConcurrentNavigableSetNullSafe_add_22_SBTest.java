package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

public class ConcurrentNavigableSetNullSafe_add_22_SBTest {

    @Test
    public void testAdd() {
        // Create a ConcurrentNavigableSetNullSafe wrapping a real TreeSet
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(new TreeSet<>());

        // Initially empty
        assertEquals(0, set.size());

        // Add a non‑null element – should succeed and increase size
        assertTrue(set.add("alpha"));
        assertEquals(1, set.size());
        assertTrue(set.contains("alpha"));

        // Adding the same element again – should return false and size stay unchanged
        assertFalse(set.add("alpha"));
        assertEquals(1, set.size());

        // Add a null element – should be accepted (null‑safe) and increase size
        assertTrue(set.add(null));
        assertEquals(2, set.size());
        assertTrue(set.contains(null));

        // Adding null again – should return false (already present) and size stay unchanged
        assertFalse(set.add(null));
        assertEquals(2, set.size());
    }
}

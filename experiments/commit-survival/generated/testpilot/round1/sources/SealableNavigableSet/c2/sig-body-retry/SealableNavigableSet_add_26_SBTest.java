package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#add(Object)}.
 */
public class SealableNavigableSet_add_26_SBTest {

    @Test
    public void testAdd() {
        // Create a backing NavigableSet and wrap it with SealableNavigableSet
        NavigableSet<String> backing = new TreeSet<>();
        SealableNavigableSet<String> sealableSet = new SealableNavigableSet<String>(backing);

        // 1. Adding a new element should succeed and return true
        assertTrue("First addition of 'alpha' should return true", sealableSet.add("alpha"));
        assertTrue("Backing set should contain the added element", backing.contains("alpha"));

        // 2. Adding a duplicate element should return false (no change)
        assertFalse("Adding duplicate 'alpha' should return false", sealableSet.add("alpha"));
        assertEquals("Backing set size should remain 1 after duplicate add", 1, backing.size());

        // 3. Seal the set and verify that further adds throw IllegalStateException
        ((Sealable) sealableSet).seal();   // Seal via the Sealable interface
        try {
            sealableSet.add("beta");
            fail("Expected IllegalStateException when adding to a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}

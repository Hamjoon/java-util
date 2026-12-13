package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableNavigableSet_removeAll_30_SBTest {

    @Test
    public void testRemoveAll() {
        // ----- setup an un‑sealed set -----
        NavigableSet<String> backing = new TreeSet<>(Arrays.asList("a", "b", "c"));
        // Explicit type argument to avoid diamond‑operator inference issues
        SealableNavigableSet<String> set = new SealableNavigableSet<String>(backing);

        // remove a present element and a non‑present element
        Collection<String> toRemove1 = Arrays.asList("a", "x");
        boolean changed1 = set.removeAll(toRemove1);
        assertTrue("removeAll should report a change when at least one element is removed", changed1);
        assertEquals("Backing set should now contain only b and c",
                new HashSet<>(Arrays.asList("b", "c")),
                new HashSet<>(set));

        // attempt to remove elements that are not present
        Collection<String> toRemove2 = Collections.singletonList("y");
        boolean changed2 = set.removeAll(toRemove2);
        assertFalse("removeAll should report no change when nothing is removed", changed2);
        assertEquals("Backing set should remain unchanged",
                new HashSet<>(Arrays.asList("b", "c")),
                new HashSet<>(set));

        // ----- seal the set and verify that removeAll is prohibited -----
        // SealableNavigableSet implements the Sealable interface; use the interface to seal.
        ((Sealable) set).seal();   // make the set immutable

        try {
            set.removeAll(Arrays.asList("b"));
            fail("Expected an IllegalStateException (or subclass) when calling removeAll on a sealed set");
        } catch (RuntimeException ex) {
            // The exact exception type is implementation‑specific; we only require it to be a RuntimeException.
            // If the library throws a more specific type (e.g., IllegalStateException), this will still pass.
            assertTrue("Exception thrown when modifying a sealed set should indicate a sealed state",
                    ex.getMessage() != null && ex.getMessage().toLowerCase().contains("sealed"));
        }

        // Ensure the sealed set's contents are unchanged
        assertEquals("Sealed set should still contain b and c",
                new HashSet<>(Arrays.asList("b", "c")),
                new HashSet<>(set));
    }
}

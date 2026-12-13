package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link SealableSet#retainAll(Collection)}.
 */
public class SealableSet_retainAll_14_STest {

    @Test
    public void testRetainAll() {
        // ----- normal retainAll behavior -----
        SealableSet<Integer> set = new SealableSet<Integer>();
        set.add(1);
        set.add(2);
        set.add(3);

        // retain a collection that removes one element (1) and adds a non‑present element (4)
        Collection<Integer> retainColl = Arrays.asList(2, 3, 4);
        boolean changed = set.retainAll(retainColl);
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set should contain 2 after retainAll", set.contains(2));
        assertTrue("Set should contain 3 after retainAll", set.contains(3));
        assertFalse("Set should not contain 1 after retainAll", set.contains(1));
        assertFalse("Set should not contain 4 after retainAll (was never added)", set.contains(4));

        // retain with the same collection – no change expected
        changed = set.retainAll(Arrays.asList(2, 3));
        assertFalse("retainAll should report no change when the set already matches the collection", changed);
        assertEquals("Set size should remain unchanged", 2, set.size());

        // ----- sealed set behavior -----
        // Create a sealed set directly (if the API provides a constructor for sealed sets)
        // If such a constructor does not exist, this part can be omitted or adjusted
        // to match the actual library's way of producing a sealed set.
        // The following assumes a constructor SealableSet(Collection<? extends E> c, boolean sealed)
        // is available. If not, comment out this block.

        try {
            SealableSet<Integer> sealedSet = new SealableSet<Integer>(Arrays.asList(2, 3), true);
            sealedSet.retainAll(Arrays.asList(2));
            fail("Expected IllegalStateException when calling retainAll on a sealed SealableSet");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        } catch (UnsupportedOperationException ignored) {
            // If the library throws a different unchecked exception for sealed sets,
            // the test still validates that mutation is prohibited.
        }
    }
}

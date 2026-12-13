package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link SealableSet#retainAll(Collection)}.
 */
public class SealableSet_retainAll_14_STest {

    @Test
    public void testRetainAll() {
        // ----- Normal operation: retain some elements -----
        SealableSet<Integer> set = new SealableSet<Integer>(Arrays.asList(1, 2, 3));
        Collection<Integer> toRetain = Arrays.asList(2, 3, 4); // 4 is not in the set

        boolean changed = set.retainAll(toRetain);
        assertTrue("retainAll should report a change when elements are removed", changed);
        Set<Integer> expectedAfterRetain = new HashSet<Integer>(Arrays.asList(2, 3));
        assertEquals("Set should contain only the retained elements", expectedAfterRetain, set);

        // ----- No change scenario: retain the same elements -----
        boolean unchanged = set.retainAll(expectedAfterRetain);
        assertFalse("retainAll should report no change when the set is already a subset", unchanged);
        assertEquals("Set should remain unchanged", expectedAfterRetain, set);

        // ----- Sealed set: any modification must fail -----
        // Create a sealed instance directly (the constructor with a sealed flag is provided by the library)
        SealableSet<Integer> sealedSet = new SealableSet<Integer>(Arrays.asList(1, 2, 3), true);

        try {
            sealedSet.retainAll(Arrays.asList(2)); // attempt to modify a sealed set
            fail("Expected IllegalStateException when calling retainAll on a sealed set");
        } catch (IllegalStateException e) {
            // Expected exception – test passes
        }
    }
}

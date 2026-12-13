package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#pollFirst()}.
 */
public class SealableNavigableSet_pollFirst_32_SBTest {

    @Test
    public void testPollFirst() {
        // ----- Normal (unsealed) operation -----
        // Create a SealableNavigableSet with a few elements.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>();
        set.addAll(Arrays.asList(5, 1, 3));

        // The first (lowest) element should be 1.
        Integer first = set.pollFirst();
        assertEquals("pollFirst should return the lowest element", Integer.valueOf(1), first);
        // The element must have been removed from the set.
        assertFalse("Element 1 should have been removed after pollFirst", set.contains(1));
        // The remaining elements should be 3 and 5.
        assertEquals("Set should now contain exactly two elements", 2, set.size());
        assertTrue(set.containsAll(Arrays.asList(3, 5)));

        // ----- Sealed operation -----
        // Seal the set – further mutating operations must fail.
        set.seal();

        try {
            set.pollFirst();
            fail("Expected IllegalStateException when pollFirst is invoked on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – the set is sealed.
            assertEquals("Object is sealed", expected.getMessage());
        }

        // Verify that the set's contents have not changed after the failed pollFirst.
        assertEquals("Sealed set should retain its elements after failed pollFirst", 2, set.size());
        assertTrue(set.containsAll(Arrays.asList(3, 5)));
    }
}

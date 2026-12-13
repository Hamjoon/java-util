package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#pollLast()}.
 */
public class SealableNavigableSet_pollLast_33_SBTest {

    @Test
    public void testPollLast() {
        // Arrange – create a backing NavigableSet with known ordering
        NavigableSet<Integer> backing = new TreeSet<>();
        backing.add(1);
        backing.add(5);
        backing.add(3);

        // Create the SealableNavigableSet wrapping the backing set
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(backing);

        // Act – poll the last element while the set is NOT sealed
        Integer last = set.pollLast();

        // Assert – the highest element (5) is returned and removed
        assertEquals(Integer.valueOf(5), last);
        assertFalse("Element 5 should have been removed", set.contains(5));
        assertEquals("Set size should be reduced after pollLast", 2, set.size());

        // Seal the set – further mutating operations must fail
        set.seal();

        // Act & Assert – pollLast on a sealed set must throw IllegalStateException
        try {
            set.pollLast();
            fail("Expected IllegalStateException when calling pollLast on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}

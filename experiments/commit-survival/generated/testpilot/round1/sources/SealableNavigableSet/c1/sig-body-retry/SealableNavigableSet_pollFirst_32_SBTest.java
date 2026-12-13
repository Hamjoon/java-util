package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#pollFirst()}.
 */
public class SealableNavigableSet_pollFirst_32_SBTest {

    @Test
    public void testPollFirst() {
        // Arrange – create a backing NavigableSet with known ordering
        NavigableSet<Integer> backing = new TreeSet<>();
        backing.add(10);
        backing.add(20);
        backing.add(30);

        // Wrap it with SealableNavigableSet (initially not sealed)
        // Explicit generic type is required for the constructor in the current library version
        SealableNavigableSet<Integer> sealableSet = new SealableNavigableSet<Integer>(backing);

        // Act – poll the first element while the set is not sealed
        Integer first = sealableSet.pollFirst();

        // Assert – the correct element is returned and removed
        assertEquals("pollFirst should return the smallest element", Integer.valueOf(10), first);
        assertEquals("Size should decrease after pollFirst", 2, sealableSet.size());
        assertFalse("The polled element must no longer be present", sealableSet.contains(10));

        // Seal the set – further modifications must be prohibited.
        // The seal operation is defined in the Sealable interface; we cast to that
        // interface to invoke it (the concrete class does not expose the method directly
        // in the version used for the test compilation).
        ((Sealable) sealableSet).seal();

        // Act & Assert – pollFirst must now throw IllegalStateException
        try {
            sealableSet.pollFirst();
            fail("Expected IllegalStateException when calling pollFirst on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected path – no further action required
        }
    }
}

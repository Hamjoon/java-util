package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests the {@code toString()} implementation of {@link SealableNavigableSet}.
 * The method should delegate to the underlying {@link NavigableSet}'s {@code toString()}
 * and therefore produce the same textual representation as a regular {@link TreeSet}
 * containing the same elements.
 */
public class SealableNavigableSet_toString_3_SBTest {

    @Test
    public void testToString() {
        // Create a backing TreeSet and wrap it with a SealableNavigableSet.
        NavigableSet<Integer> backingSet = new TreeSet<>();
        SealableNavigableSet<Integer> sealableSet = new SealableNavigableSet<>(backingSet);

        // Populate the sealable set with a few unordered elements.
        sealableSet.add(3);
        sealableSet.add(1);
        sealableSet.add(2);

        // Build a regular NavigableSet (TreeSet) with the same elements.
        NavigableSet<Integer> referenceSet = new TreeSet<>(Arrays.asList(3, 1, 2));

        // The string representations must be identical.
        assertEquals("SealableNavigableSet.toString() should match the underlying set's toString()",
                     referenceSet.toString(),
                     sealableSet.toString());
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests the {@code hashCode()} implementation of {@link SealableNavigableSet}.
 * The contract of {@code SealableNavigableSet#hashCode()} is to delegate to the
 * underlying {@link NavigableSet#hashCode()}.
 *
 * This version of the test avoids calling a non‑existent {@code seal()} method
 * (the current implementation of {@code SealableNavigableSet} does not expose
 * such a method) and constructs the set using the constructor that accepts a
 * backing {@link NavigableSet}.
 */
public class SealableNavigableSet_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Create a reference NavigableSet with known contents.
        NavigableSet<String> reference = new TreeSet<>();
        reference.add("alpha");
        reference.add("beta");
        reference.add("gamma");

        // Create a SealableNavigableSet backed by a TreeSet and populate it
        // with the same elements.
        SealableNavigableSet<String> sealable = new SealableNavigableSet<>(new TreeSet<>());
        sealable.addAll(reference);

        // Verify that the hash codes are identical.
        assertEquals("Hash code should match the underlying set",
                reference.hashCode(), sealable.hashCode());

        // Mutate the reference set and ensure the sealable set's hash code does NOT change
        // (because it is independent of the reference set).
        reference.add("delta");
        assertNotEquals("Hash code should differ after the reference set changes",
                reference.hashCode(), sealable.hashCode());
    }
}

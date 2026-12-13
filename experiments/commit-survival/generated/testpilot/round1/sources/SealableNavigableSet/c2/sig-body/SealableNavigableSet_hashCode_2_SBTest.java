package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Set;

/**
 * Tests the {@code hashCode()} implementation of {@link SealableNavigableSet}.
 * The contract of {@code SealableNavigableSet#hashCode()} is to delegate to the
 * underlying {@link NavigableSet#hashCode()}.
 */
public class SealableNavigableSet_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Create a reference NavigableSet with known contents.
        NavigableSet<String> reference = new TreeSet<>();
        reference.add("alpha");
        reference.add("beta");
        reference.add("gamma");

        // Create a SealableNavigableSet and populate it with the same elements.
        SealableNavigableSet<String> sealable = new SealableNavigableSet<>();
        sealable.addAll(reference);

        // Verify that the hash codes are identical before sealing.
        assertEquals("Hash code should match the underlying set before sealing",
                reference.hashCode(), sealable.hashCode());

        // Seal the set (makes it immutable) and verify the hash code remains the same.
        sealable.seal();
        assertEquals("Hash code should remain unchanged after sealing",
                reference.hashCode(), sealable.hashCode());

        // Mutate the reference set and ensure the sealable set's hash code does NOT change
        // (because it is now sealed and independent of the reference set).
        reference.add("delta");
        assertNotEquals("Hash code should differ after the reference set changes",
                reference.hashCode(), sealable.hashCode());
    }
}

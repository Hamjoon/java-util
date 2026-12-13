package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Arrays;

/**
 * Tests the {@code hashCode()} implementation of {@link SealableSet}.
 * The contract of {@code SealableSet#hashCode()} is to delegate to the
 * underlying {@code Set}'s {@code hashCode()} method, therefore the
 * result must be identical to the hash code of a regular {@code HashSet}
 * containing the same elements.
 */
public class SealableSet_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // SealableSet is not a generic class, so we instantiate it as a raw type.
        SealableSet sealableSet = new SealableSet();
        sealableSet.add("alpha");
        sealableSet.add("beta");
        sealableSet.add("gamma");

        // Compute the expected hash code using a plain HashSet with the same elements.
        HashSet<String> referenceSet = new HashSet<>(Arrays.asList("alpha", "beta", "gamma"));
        int expectedHash = referenceSet.hashCode();

        // Verify that SealableSet#hashCode() returns the same value.
        assertEquals("SealableSet hashCode should match the underlying set's hashCode",
                     expectedHash, sealableSet.hashCode());
    }
}

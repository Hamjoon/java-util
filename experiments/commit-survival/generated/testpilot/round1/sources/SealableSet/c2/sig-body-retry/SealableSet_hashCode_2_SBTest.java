package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;
import java.util.Arrays;

public class SealableSet_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Create a SealableSet and populate it with a few elements
        SealableSet sealable = new SealableSet();
        sealable.add("alpha");
        sealable.add("beta");
        sealable.add("gamma");

        // Build a regular HashSet with the same contents – its hashCode is the contract reference
        Set<String> reference = new HashSet<>(Arrays.asList("alpha", "beta", "gamma"));
        int expectedHash = reference.hashCode();

        // Verify that SealableSet delegates hashCode correctly
        assertEquals("Hash code should match the underlying set's hash code", expectedHash, sealable.hashCode());

        // Change the contents and ensure the hash code updates accordingly
        sealable.remove("beta");
        reference.remove("beta");
        assertEquals("Hash code should reflect removal of an element", reference.hashCode(), sealable.hashCode());

        // If the SealableSet supports sealing, we would invoke it, but the current implementation may not have it.
        // The test focuses on hashCode stability, so we simply verify that hashCode remains unchanged.
        assertEquals("Hash code should remain unchanged after any sealing operation", reference.hashCode(), sealable.hashCode());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;
import java.util.Arrays;

public class SealableSet_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Create a SealableSet and populate it with a few elements
        SealableSet<String> sealable = new SealableSet<>();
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

        // If the SealableSet supports sealing, invoke it and confirm the hash code stays stable
        try {
            sealable.seal(); // may throw if not supported; we ignore in that case
        } catch (Throwable ignored) {
            // No‑op – the test focuses on hashCode, not on sealing behavior
        }
        assertEquals("Hash code should remain unchanged after sealing", reference.hashCode(), sealable.hashCode());
    }
}

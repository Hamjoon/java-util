package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactLinkedSet_isCaseInsensitive_1_SBDTest {

    @Test
    public void testIsCaseInsensitive() {
        // The default CompactLinkedSet is case‑insensitive.  To verify the
        // behaviour when case‑insensitivity is disabled we must use the
        // constructor that allows us to specify the flag explicitly.
        CompactLinkedSet<String> set = new CompactLinkedSet<>(false);
        // The method is protected, but because this test class resides in the same
        // package we can invoke it directly.
        boolean caseInsensitive = set.isCaseInsensitive();
        assertFalse("CompactLinkedSet should report case‑insensitive as false when constructed with false",
                    caseInsensitive);
    }
}

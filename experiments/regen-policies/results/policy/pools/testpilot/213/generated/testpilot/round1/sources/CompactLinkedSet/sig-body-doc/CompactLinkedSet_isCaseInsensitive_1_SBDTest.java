package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactLinkedSet_isCaseInsensitive_1_SBDTest {

    @Test
    public void testIsCaseInsensitive() {
        // The default CompactLinkedSet should not be case‑insensitive.
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        // The method is protected, but because this test class resides in the same package
        // we can invoke it directly.
        boolean caseInsensitive = set.isCaseInsensitive();
        assertFalse("CompactLinkedSet should report case‑insensitive as false by default", caseInsensitive);
    }
}

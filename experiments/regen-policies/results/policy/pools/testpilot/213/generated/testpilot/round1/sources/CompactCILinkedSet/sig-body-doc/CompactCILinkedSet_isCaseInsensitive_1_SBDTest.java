package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCILinkedSet_isCaseInsensitive_1_SBDTest {

    /**
     * A concrete subclass that exposes the protected {@code isCaseInsensitive}
     * method for testing purposes.
     */
    private static class TestableCompactCILinkedSet<E> extends CompactCILinkedSet<E> {
        public boolean exposeIsCaseInsensitive() {
            // Calls the protected method defined in CompactCILinkedSet
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        TestableCompactCILinkedSet<String> set = new TestableCompactCILinkedSet<>();
        // The contract of CompactCILinkedSet states that it is case‑insensitive,
        // therefore the protected method should return true.
        assertTrue("CompactCILinkedSet should report case‑insensitive behavior", set.exposeIsCaseInsensitive());
    }
}

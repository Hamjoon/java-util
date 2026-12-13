package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactLinkedSet_isCaseInsensitive_1_SBTest {

    /**
     * Subclass that exposes the protected {@code isCaseInsensitive()} method for testing.
     */
    private static class TestableCompactLinkedSet<E> extends CompactLinkedSet<E> {
        // Default constructor – delegates to the superclass default (case‑insensitive = false)
        public TestableCompactLinkedSet() {
            super();
        }

        // Constructor that allows us to specify the case‑insensitivity flag
        public TestableCompactLinkedSet(boolean caseInsensitive) {
            super(caseInsensitive);
        }

        // Public wrapper that simply calls the protected method we want to test
        public boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        // 1. Default instance – should be case‑sensitive (i.e., isCaseInsensitive() == false)
        TestableCompactLinkedSet<String> defaultSet = new TestableCompactLinkedSet<>();
        assertFalse("Default CompactLinkedSet should not be case‑insensitive", defaultSet.exposeIsCaseInsensitive());

        // 2. Explicitly case‑insensitive instance – should return true
        TestableCompactLinkedSet<String> ciSet = new TestableCompactLinkedSet<>(true);
        assertTrue("CompactLinkedSet constructed with true should be case‑insensitive", ciSet.exposeIsCaseInsensitive());

        // 3. Explicitly case‑sensitive instance – should return false
        TestableCompactLinkedSet<String> csSet = new TestableCompactLinkedSet<>(false);
        assertFalse("CompactLinkedSet constructed with false should not be case‑insensitive", csSet.exposeIsCaseInsensitive());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_isCaseInsensitive_20_SDTest {

    /**
     * Simple concrete subclass that exposes the protected {@code isCaseInsensitive()}
     * method for testing purposes.
     */
    private static class TestCompactSet<E> extends CompactSet<E> {
        // The protected constructor of CompactSet is used to set the case‑insensitivity flag.
        public TestCompactSet(boolean caseInsensitive) {
            super(caseInsensitive);
        }

        // Public wrapper that simply forwards to the protected method.
        public boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        // When the set is created as case‑insensitive, the protected flag should be true.
        TestCompactSet<String> caseInsensitiveSet = new TestCompactSet<>(true);
        assertTrue("CompactSet should report case‑insensitive when constructed with true",
                caseInsensitiveSet.exposeIsCaseInsensitive());

        // When the set is created as case‑sensitive, the protected flag should be false.
        TestCompactSet<String> caseSensitiveSet = new TestCompactSet<>(false);
        assertFalse("CompactSet should report case‑sensitive when constructed with false",
                caseSensitiveSet.exposeIsCaseInsensitive());
    }
}

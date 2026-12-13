package com.cedarsoftware.util;

import org.junit.Test;
import java.util.ArrayList;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class CompactSet_isCaseInsensitive_20_SDTest {

    /**
     * Concrete subclass that allows us to construct a {@link CompactSet}
     * and to expose the protected {@code isCaseInsensitive()} method.
     *
     * The original {@code CompactSet} does not provide a constructor that
     * accepts a {@code boolean}.  To be able to test both the true and false
     * states we create the set using the public {@code Collection} constructor
     * and then, via reflection, set the internal {@code caseInsensitive}
     * flag to the desired value.
     */
    private static class TestCompactSet<E> extends CompactSet<E> {
        /**
         * Creates a {@code CompactSet} and forces the internal
         * {@code caseInsensitive} flag to the supplied value.
         *
         * @param caseInsensitive the value we want the set to report
         */
        public TestCompactSet(boolean caseInsensitive) {
            // Use the public Collection‑based constructor (empty list)
            super(new ArrayList<E>());

            // The flag is stored in a private field named "caseInsensitive".
            // We set it via reflection so that the real implementation of
            // {@code isCaseInsensitive()} can be exercised.
            try {
                Field f = CompactSet.class.getDeclaredField("caseInsensitive");
                f.setAccessible(true);
                f.set(this, caseInsensitive);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set caseInsensitive flag via reflection", e);
            }
        }

        /** Public wrapper that forwards to the protected method. */
        public boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        // Verify the flag when the set is constructed as case‑insensitive.
        TestCompactSet<String> caseInsensitiveSet = new TestCompactSet<>(true);
        assertTrue("CompactSet should report case‑insensitive when constructed with true",
                caseInsensitiveSet.exposeIsCaseInsensitive());

        // Verify the flag when the set is constructed as case‑sensitive.
        TestCompactSet<String> caseSensitiveSet = new TestCompactSet<>(false);
        assertFalse("CompactSet should report case‑sensitive when constructed with false",
                caseSensitiveSet.exposeIsCaseInsensitive());
    }
}

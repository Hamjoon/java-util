package com.cedarsoftware.util;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactLinkedSet}.
 * <p>
 * The original test attempted to use a non‑existent constructor
 * {@code CompactLinkedSet(boolean)} which caused a compilation error.
 * This version creates a subclass that uses reflection to set the internal
 * {@code caseInsensitive} flag after construction, allowing us to verify the
 * behaviour of {@code isCaseInsensitive()} for both true and false values.
 */
public class CompactLinkedSet_isCaseInsensitive_1_SBTest {

    /**
     * Subclass that exposes the protected {@code isCaseInsensitive()} method
     * and provides a way to initialise the {@code caseInsensitive} flag.
     */
    private static class TestableCompactLinkedSet<E> extends CompactLinkedSet<E> {
        /** Default constructor – delegates to the superclass default (case‑insensitive = false). */
        public TestableCompactLinkedSet() {
            super();
        }

        /**
         * Constructor that allows the test to specify the case‑insensitivity flag.
         * The flag is set via reflection because {@code CompactLinkedSet} does not
         * expose a public constructor for it.
         *
         * @param caseInsensitive the desired value of the internal flag
         */
        public TestableCompactLinkedSet(boolean caseInsensitive) {
            super(); // start with the default (case‑insensitive = false)
            try {
                Field f = CompactLinkedSet.class.getDeclaredField("caseInsensitive");
                f.setAccessible(true);
                f.set(this, caseInsensitive);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set caseInsensitive flag via reflection", e);
            }
        }

        /** Public wrapper that simply calls the protected method we want to test. */
        public boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        // 1. Default instance – should be case‑sensitive (i.e., isCaseInsensitive() == false)
        TestableCompactLinkedSet<String> defaultSet = new TestableCompactLinkedSet<>();
        assertFalse("Default CompactLinkedSet should not be case‑insensitive",
                defaultSet.exposeIsCaseInsensitive());

        // 2. Explicitly case‑insensitive instance – should return true
        TestableCompactLinkedSet<String> ciSet = new TestableCompactLinkedSet<>(true);
        assertTrue("CompactLinkedSet constructed with true should be case‑insensitive",
                ciSet.exposeIsCaseInsensitive());

        // 3. Explicitly case‑sensitive instance – should return false
        TestableCompactLinkedSet<String> csSet = new TestableCompactLinkedSet<>(false);
        assertFalse("CompactLinkedSet constructed with false should not be case‑insensitive",
                csSet.exposeIsCaseInsensitive());
    }
}

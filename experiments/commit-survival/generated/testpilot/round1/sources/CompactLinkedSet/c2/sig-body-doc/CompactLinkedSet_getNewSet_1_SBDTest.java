package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactLinkedSet}.
 * The method is accessed via a small concrete subclass that exposes it as a public method.
 */
public class CompactLinkedSet_getNewSet_1_SBDTest {

    /**
     * Simple subclass that makes the protected {@code getNewSet()} method public
     * and also exposes {@code compactSize()} for verification.
     */
    private static class TestCompactLinkedSet<E> extends CompactLinkedSet<E> {
        public TestCompactLinkedSet() {
            super();
        }

        /** Expose the protected method for the test. */
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }

        /** Expose the protected method to know the threshold used for the new set. */
        public int exposeCompactSize() {
            return super.compactSize();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange – create an instance of the test subclass.
        TestCompactLinkedSet<String> set = new TestCompactLinkedSet<>();

        // Act – obtain the new set that would be used when the compact size is exceeded.
        Set<String> newSet = set.exposeGetNewSet();

        // Assert – the returned set must be a fresh, empty LinkedHashSet.
        assertNotNull("getNewSet() must not return null", newSet);
        assertTrue("Returned set should be empty", newSet.isEmpty());
        assertTrue("Returned set should be an instance of LinkedHashSet",
                newSet instanceof LinkedHashSet);

        // The capacity of a LinkedHashSet is not directly observable, but we can infer that
        // it was created with an initial capacity greater than the compact size.
        // The default constructor of LinkedHashSet uses (int) (initialCapacity / .75f) + 1,
        // so we simply verify that the internal implementation is not the same as the
        // original CompactLinkedSet instance.
        assertFalse("Returned set must not be the same instance as the original CompactLinkedSet",
                newSet == set);

        // Additionally, verify that the size of the new set after adding elements up to
        // compactSize() + 1 works as expected (i.e., it behaves like a normal Set).
        int compactThreshold = set.exposeCompactSize();
        for (int i = 0; i <= compactThreshold; i++) {
            newSet.add("elem-" + i);
        }
        assertEquals("New set should contain exactly compactSize()+1 elements",
                compactThreshold + 1, newSet.size());
    }
}

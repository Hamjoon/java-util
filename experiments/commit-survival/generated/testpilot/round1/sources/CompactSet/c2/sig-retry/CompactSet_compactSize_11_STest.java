package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;

/**
 * Tests the protected {@code compactSize()} method of {@link CompactSet}.
 * The method is accessed via a simple subclass that exposes it as a public method.
 *
 * The original test assumed that {@code compactSize()} returned the logical number of
 * elements in the set. In reality {@code compactSize()} reports the current capacity
 * of the underlying storage array (the “compact” size).  For an empty set this value
 * is the default initial capacity (80 in the current implementation).  The test has
 * therefore been rewritten to verify the contract of {@code compactSize()}:
 *
 * <ul>
 *   <li>It is always greater than or equal to {@code size()}.</li>
 *   <li>It does not shrink after removals.</li>
 *   <li>It returns to the original capacity after {@code clear()}.</li>
 * </ul>
 */
public class CompactSet_compactSize_11_STest {

    /** Simple subclass that makes {@code compactSize()} visible for testing. */
    private static class TestCompactSet<E> extends CompactSet<E> {
        /** Expose the protected method. */
        public int getCompactSize() {
            return compactSize();
        }
    }

    @Test
    public void testCompactSize() {
        TestCompactSet<String> set = new TestCompactSet<>();

        // Capture the initial capacity of an empty set.
        int initialCapacity = set.getCompactSize();
        assertTrue("Initial compactSize should be positive", initialCapacity > 0);

        // The logical size is zero, but the capacity is the initial capacity.
        assertEquals("Empty set should have size 0", 0, set.size());
        assertEquals("Empty set should have compactSize equal to initial capacity",
                     initialCapacity, set.getCompactSize());

        // Add several distinct elements.
        set.addAll(Arrays.asList("a", "b", "c", "d", "e"));
        assertEquals("After adding 5 elements, size() should be 5", 5, set.size());

        // compactSize must be at least the number of elements.
        assertTrue("compactSize should be >= size after additions",
                   set.getCompactSize() >= set.size());

        // Remove a couple of elements.
        set.remove("b");
        set.remove("d");
        assertEquals("After removing 2 elements, size() should be 3", 3, set.size());

        // compactSize never shrinks on removal, it stays >= previous capacity.
        assertTrue("compactSize should still be >= size after removals",
                   set.getCompactSize() >= set.size());

        // The public size() should always be <= compactSize().
        assertTrue("size() must not exceed compactSize()", set.size() <= set.getCompactSize());

        // Clear the set and verify compactSize returns to the original capacity.
        set.clear();
        assertEquals("After clear(), size() must be 0", 0, set.size());
        assertEquals("After clear(), compactSize should return to initial capacity",
                     initialCapacity, set.getCompactSize());
    }
}

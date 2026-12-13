package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;

/**
 * Tests the protected {@code compactSize()} method of {@link CompactSet}.
 * The method is accessed via a simple subclass that exposes it as a public method.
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

        // Initially the set is empty.
        assertEquals("Empty set should have compactSize 0", 0, set.getCompactSize());

        // Add several distinct elements.
        set.addAll(Arrays.asList("a", "b", "c", "d", "e"));
        assertEquals("After adding 5 elements, compactSize should be 5", 5, set.getCompactSize());

        // Remove a couple of elements.
        set.remove("b");
        set.remove("d");
        assertEquals("After removing 2 elements, compactSize should be 3", 3, set.getCompactSize());

        // The public size() should always match compactSize().
        assertEquals("Public size() must equal compactSize()", set.size(), set.getCompactSize());

        // Clear the set and verify compactSize returns to zero.
        set.clear();
        assertEquals("After clear(), compactSize should be 0", 0, set.getCompactSize());
    }
}

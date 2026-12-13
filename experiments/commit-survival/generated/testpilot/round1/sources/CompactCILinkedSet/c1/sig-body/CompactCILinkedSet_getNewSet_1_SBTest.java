package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class CompactCILinkedSet_getNewSet_1_SBTest {

    /**
     * Subclass that makes the protected {@code getNewSet()} method visible for testing.
     */
    private static class TestableCompactCILinkedSet<E> extends CompactCILinkedSet<E> {
        Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange – create a testable instance
        TestableCompactCILinkedSet<String> set = new TestableCompactCILinkedSet<>();

        // Act – obtain a fresh set via the protected method
        Set<String> newSet = set.exposeGetNewSet();

        // Assert – the returned set must be non‑null and empty
        assertNotNull("getNewSet() should not return null", newSet);
        assertTrue("New set should be empty", newSet.isEmpty());

        // Assert – the concrete implementation must be CaseInsensitiveSet
        assertTrue("New set should be an instance of CaseInsensitiveSet",
                newSet instanceof CaseInsensitiveSet);

        // Additional behavioural check: case‑insensitive handling
        newSet.add("Hello");
        assertEquals("Set should contain exactly one element after adding 'Hello'", 1, newSet.size());

        // Adding the same word with different case must not increase the size
        newSet.add("hello");
        assertEquals("Set should still contain one element after adding case‑variant 'hello'",
                1, newSet.size());

        // Verify that the element can be retrieved case‑insensitively
        assertTrue("Set should contain 'HELLO' (case‑insensitive lookup)", newSet.contains("HELLO"));
    }
}

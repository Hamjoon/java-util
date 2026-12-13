package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactCILinkedSetTest {

    /**
     * Helper subclass that exposes protected members of CompactCILinkedSet for testing.
     */
    private static class ExposedCompactCILinkedSet<E> extends CompactCILinkedSet<E> {
        ExposedCompactCILinkedSet() { super(); }
        ExposedCompactCILinkedSet(Collection<E> other) { super(other); }

        /** Expose the protected getNewSet() method. */
        public Set<E> exposeNewSet() {
            return super.getNewSet();
        }

        /** Expose the protected compactSize() method. */
        public int exposeCompactSize() {
            return super.compactSize();
        }

        /** Expose the protected isCaseInsensitive() method. */
        public boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitiveFlag() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        // The overridden method should always return true.
        assertTrue("CompactCILinkedSet must be case‑insensitive", set.isCaseInsensitive());
    }

    @Test
    public void testGetNewSetReturnsCaseInsensitiveSet() {
        ExposedCompactCILinkedSet<String> set = new ExposedCompactCILinkedSet<>();
        Set<String> newSet = set.exposeNewSet();

        // The implementation returns a CaseInsensitiveSet – we verify by class name.
        assertNotNull("getNewSet() must not return null", newSet);
        String className = newSet.getClass().getSimpleName();
        assertTrue("Expected a CaseInsensitiveSet, got: " + className,
                className.contains("CaseInsensitiveSet"));
    }

    @Test
    public void testAddAndContainsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();

        assertTrue("First add should succeed", set.add("Foo"));
        assertTrue("Contains should be case‑insensitive (lower)", set.contains("foo"));
        assertTrue("Contains should be case‑insensitive (upper)", set.contains("FOO"));
        assertEquals("Size must be 1 after adding a case‑insensitive duplicate", 1, set.size());

        // Adding the same value with different case must return false (already present)
        assertFalse("Adding a duplicate with different case should return false", set.add("fOo"));
        assertEquals("Size must stay 1 after duplicate add", 1, set.size());
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("Bar");

        assertTrue("Remove should succeed irrespective of case", set.remove("bAr"));
        assertFalse("Set should be empty after removal", set.contains("Bar"));
        assertEquals("Size must be zero after removal", 0, set.size());
    }

    @Test
    public void testConstructorFromCollectionDeduplicatesCaseInsensitive() {
        List<String> source = Arrays.asList("Alpha", "beta", "ALPHA", "Beta", "Gamma");
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);

        // "Alpha"/"ALPHA" and "beta"/"Beta" are duplicates under case‑insensitivity.
        assertEquals("Constructor must deduplicate case‑insensitively", 3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("BETA"));
        assertTrue(set.contains("gamma"));
    }

    @Test
    public void testIterationOrderPreserved() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        List<String> insertionOrder = Arrays.asList("first", "second", "third", "fourth");
        for (String s : insertionOrder) {
            set.add(s);
        }

        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }

        assertEquals("Iteration order must follow insertion order", insertionOrder, iterated);
    }

    @Test
    public void testClearEmptiesSet() {
        CompactCILinkedSet<Integer> set = new CompactCILinkedSet<>();
        set.add(1);
        set.add(2);
        set.add(3);
        assertFalse("Set should not be empty before clear", set.isEmpty());

        set.clear();
        assertTrue("Set must be empty after clear", set.isEmpty());
        assertEquals("Size must be zero after clear", 0, set.size());
    }

    @Test
    public void testNullElementHandling() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();

        assertTrue("Adding null should succeed", set.add(null));
        assertTrue("Set must contain null after addition", set.contains(null));
        assertEquals("Size must be 1 after adding null", 1, set.size());

        assertTrue("Removing null should succeed", set.remove(null));
        assertFalse("Set must not contain null after removal", set.contains(null));
        assertEquals("Size must be 0 after removing null", 0, set.size());
    }

    @Test
    public void testTransitionBeyondCompactSizeKeepsLinkedBehaviour() {
        ExposedCompactCILinkedSet<String> set = new ExposedCompactCILinkedSet<>();
        int compactSize = set.exposeCompactSize();

        // Insert compactSize + 2 elements to force transition to the linked delegate.
        for (int i = 0; i < compactSize + 2; i++) {
            set.add("key" + i);
        }

        // Verify that iteration order is still insertion order after the transition.
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < compactSize + 2; i++) {
            expected.add("key" + i);
        }

        List<String> actual = new ArrayList<>();
        for (String s : set) {
            actual.add(s);
        }

        assertEquals("After crossing compactSize, iteration order must remain insertion order",
                expected, actual);
    }
}

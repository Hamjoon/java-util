package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactCILinkedSet}.
 *
 * The tests exercise:
 * <ul>
 *   <li>Both constructors (empty and collection‑based)</li>
 *   <li>Case‑insensitive semantics for {@code add}, {@code contains}, {@code remove}</li>
 *   <li>Insertion‑order preservation via the iterator and {@code toArray}</li>
 *   <li>Bulk operations: {@code addAll}, {@code retainAll}, {@code removeAll}</li>
 *   <li>Standard {@code Set} contract methods: {@code size}, {@code isEmpty},
 *       {@code clear}, {@code equals}, {@code hashCode}</li>
 *   <li>Protected helper methods made visible because the test class is in the same package:
 *       {@code isCaseInsensitive()} and {@code getNewSet()}</li>
 * </ul>
 */
public class CompactCILinkedSetTest {

    /* ---------------------------------------------------------------------- */
    /*  Constructor tests                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void emptyConstructorCreatesEmptySet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("Set should be empty after default construction", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
        assertTrue("Case‑insensitive flag must be true", set.isCaseInsensitive());
        assertNull("Deprecated getNewSet() must return null", set.getNewSet());
    }

    @Test
    public void collectionConstructorCopiesElementsCaseInsensitively() {
        List<String> source = Arrays.asList("Apple", "Banana", "apple", "CHERRY");
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);

        // Duplicates differing only by case must be merged
        assertEquals("Duplicate (Apple/apple) should collapse to one entry", 3, set.size());

        // Case‑insensitive contains checks
        assertTrue(set.contains("APPLE"));
        assertTrue(set.contains("banana"));
        assertTrue(set.contains("cherry"));
        assertFalse(set.contains("Durian"));
    }

    @Test(expected = NullPointerException.class)
    public void collectionConstructorRejectsNull() {
        new CompactCILinkedSet<String>(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic add / contains / remove (case‑insensitive)                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void addIsCaseInsensitiveAndPreservesInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue(set.add("One"));
        assertTrue(set.add("Two"));
        assertTrue(set.add("Three"));

        // Adding a duplicate with different case must return false and not change size
        assertFalse("Adding duplicate with different case must return false", set.add("ONE"));
        assertEquals(3, set.size());

        // Verify iteration order matches insertion order (ignoring the duplicate)
        Iterator<String> it = set.iterator();
        assertEquals("One", it.next());
        assertEquals("Two", it.next());
        assertEquals("Three", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void containsIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("Alpha");
        set.add("Beta");

        assertTrue(set.contains("ALPHA"));
        assertTrue(set.contains("beta"));
        assertFalse(set.contains("Gamma"));
    }

    @Test
    public void removeIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("Delta");
        set.add("Epsilon");

        assertTrue(set.remove("DELTA"));
        assertFalse(set.contains("delta"));
        assertEquals(1, set.size());

        // Removing a non‑present element should return false
        assertFalse(set.remove("Zeta"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Bulk operations                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void addAllMergesDuplicatesCaseInsensitively() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("A");

        List<String> toAdd = Arrays.asList("b", "C", "a", "c");
        boolean changed = set.addAll(toAdd);
        assertTrue("addAll should report change when new elements are added", changed);
        assertEquals("Duplicates (a/A, c/C) must be merged", 3, set.size());

        // Verify order: original "A" (preserved), then "b", then "C"
        Iterator<String> it = set.iterator();
        assertEquals("A", it.next());
        assertEquals("b", it.next());
        assertEquals("C", it.next());
    }

    @Test
    public void retainAllKeepsOnlySpecifiedElementsCaseInsensitively() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("one", "two", "three", "four"));

        boolean changed = set.retainAll(Arrays.asList("TWO", "FOUR", "five"));
        assertTrue("retainAll should report change when elements are removed", changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("two"));
        assertTrue(set.contains("four"));
        assertFalse(set.contains("one"));
    }

    @Test
    public void removeAllEliminatesElementsCaseInsensitively() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("cat", "dog", "mouse"));

        boolean changed = set.removeAll(Arrays.asList("DOG", "MOUSE"));
        assertTrue("removeAll should report change when elements are removed", changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("cat"));
        assertFalse(set.contains("dog"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Miscellaneous Set contract methods                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void clearEmptiesSet() {
        CompactCILinkedSet<Integer> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty());

        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void toArrayPreservesInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("first", "second", "third"));

        Object[] array = set.toArray();
        assertArrayEquals(new Object[]{"first", "second", "third"}, array);
    }

    @Test
    public void toTypedArrayPreservesInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));

        String[] typed = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"x", "y", "z"}, typed);
    }

    @Test
    public void equalsAndHashCodeRespectCaseInsensitivityAndOrder() {
        CompactCILinkedSet<String> set1 = new CompactCILinkedSet<>();
        set1.addAll(Arrays.asList("a", "b", "c"));

        CompactCILinkedSet<String> set2 = new CompactCILinkedSet<>();
        set2.addAll(Arrays.asList("A", "B", "C"));

        assertEquals("Sets with same logical elements must be equal", set1, set2);
        assertEquals("Hash codes must match for equal sets", set1.hashCode(), set2.hashCode());

        // Different order should still be equal because Set semantics ignore order
        CompactCILinkedSet<String> set3 = new CompactCILinkedSet<>();
        set3.addAll(Arrays.asList("c", "b", "a"));
        assertEquals(set1, set3);
    }

    @Test
    public void containsAllIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("alpha", "beta", "gamma"));

        assertTrue(set.containsAll(Arrays.asList("ALPHA", "Beta")));
        assertFalse(set.containsAll(Arrays.asList("alpha", "delta")));
    }

    @Test
    public void iteratorDoesNotAllowModification() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("one", "two"));
        Iterator<String> it = set.iterator();
        assertEquals("one", it.next());

        try {
            it.remove();
            fail("Iterator.remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Direct tests of protected helper methods (visible in same package)   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void protectedIsCaseInsensitiveReturnsTrue() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("isCaseInsensitive() must return true for this subclass", set.isCaseInsensitive());
    }

    @Test
    public void protectedGetNewSetReturnsNull() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertNull("getNewSet() is deprecated and should return null", set.getNewSet());
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactCILinkedSetTest {

    /* ----------------------------------------------------------------------
     * Helper method to create a collection with the given elements.
     * ---------------------------------------------------------------------- */
    private static <E> Collection<E> asCollection(E... elements) {
        return Arrays.asList(elements);
    }

    /* ----------------------------------------------------------------------
     * Constructor tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("Set should be empty after default construction", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
    }

    @Test
    public void testCollectionConstructorCopiesElementsCaseInsensitive() {
        Collection<String> source = asCollection("Alpha", "beta", "GAMMA", "alpha", "BETA");
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);

        // Because the set is case‑insensitive, duplicates differing only by case are collapsed.
        assertEquals("Set should contain three unique values ignoring case", 3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("BETA"));
        assertTrue(set.contains("Gamma"));
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorRejectsNull() {
        new CompactCILinkedSet<String>(null);
    }

    /* ----------------------------------------------------------------------
     * Case‑insensitivity behavior
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue(set.add("Test"));
        assertFalse("Adding a case‑variant should be rejected as duplicate", set.add("test"));
        assertEquals(1, set.size());
        assertTrue(set.contains("TEST"));
    }

    @Test
    public void testContainsIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("HelloWorld");
        assertTrue(set.contains("helloworld"));
        assertTrue(set.contains("HELLOWORLD"));
        assertFalse(set.contains("Hello World")); // different string
    }

    @Test
    public void testRemoveIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("RemoveMe");
        assertTrue(set.remove("removeme"));
        assertFalse(set.contains("REMOVEme"));
        assertEquals(0, set.size());
    }

    /* ----------------------------------------------------------------------
     * Order preservation (linked behavior)
     * ---------------------------------------------------------------------- */
    @Test
    public void testIterationPreservesInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        List<String> expected = Arrays.asList("first", "second", "third");
        for (String s : expected) {
            set.add(s);
        }

        List<String> actual = new ArrayList<>();
        for (String s : set) {
            actual.add(s);
        }

        assertEquals("Iteration order should match insertion order", expected, actual);
    }

    @Test
    public void testToArrayPreservesOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("one");
        set.add("two");
        set.add("three");

        Object[] array = set.toArray();
        assertArrayEquals(new Object[]{"one", "two", "three"}, array);
    }

    @Test
    public void testToTypedArrayPreservesOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("A");
        set.add("B");
        set.add("C");

        String[] array = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"A", "B", "C"}, array);
    }

    /* ----------------------------------------------------------------------
     * Mutating operations
     * ---------------------------------------------------------------------- */
    @Test
    public void testClearEmptiesSet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("x");
        set.add("y");
        assertFalse(set.isEmpty());

        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElements() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(asCollection("a", "b", "c", "d"));
        boolean changed = set.retainAll(asCollection("B", "D"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("b"));
        assertTrue(set.contains("d"));
        assertFalse(set.contains("a"));
    }

    @Test
    public void testRemoveAllEliminatesSpecifiedElements() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(asCollection("alpha", "beta", "gamma"));
        boolean changed = set.removeAll(asCollection("BETA", "delta"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertFalse(set.contains("beta"));
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("gamma"));
    }

    /* ----------------------------------------------------------------------
     * Equality and hashCode
     * ---------------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCodeAreCaseInsensitive() {
        CompactCILinkedSet<String> set1 = new CompactCILinkedSet<>();
        CompactCILinkedSet<String> set2 = new CompactCILinkedSet<>();

        set1.addAll(asCollection("One", "Two"));
        set2.addAll(asCollection("one", "TWO"));

        assertEquals("Sets with same elements ignoring case should be equal", set1, set2);
        assertEquals("Hash codes must match for equal sets", set1.hashCode(), set2.hashCode());
    }

    @Test
    public void testEqualsWithDifferentTypesReturnsFalse() {
        CompactCILinkedSet<String> ciSet = new CompactCILinkedSet<>();
        ciSet.add("x");
        Set<String> hashSet = new HashSet<>();
        hashSet.add("x");
        assertFalse(ciSet.equals(hashSet));
    }

    /* ----------------------------------------------------------------------
     * Protected API exposure (same package, therefore accessible)
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsCaseInsensitiveProtectedMethod() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("isCaseInsensitive() must return true for CI set", set.isCaseInsensitive());
    }

    @Test
    public void testGetNewSetProtectedMethodReturnsNull() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertNull("getNewSet() is overridden to return null", set.getNewSet());
    }

    /* ----------------------------------------------------------------------
     * Null handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddNullElement() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // Adding another null should be considered a duplicate
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testContainsNullWhenNotPresent() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertFalse(set.contains(null));
    }
}

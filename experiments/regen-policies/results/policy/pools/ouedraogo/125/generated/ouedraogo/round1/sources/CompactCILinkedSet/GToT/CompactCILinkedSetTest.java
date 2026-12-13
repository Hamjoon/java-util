package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

/**
 * Test suite for {@link CompactCILinkedSet}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors.</li>
 *   <li>Inherited public Set methods (add, remove, contains, etc.) with a focus on the
 *       case‑insensitive behaviour that this subclass guarantees.</li>
 *   <li>Edge‑case scenarios such as null arguments, duplicate entries differing only by case,
 *       and order preservation (insertion order).</li>
 *   <li>Exception handling (e.g., {@link NullPointerException} from the collection‑taking
 *       constructor).</li>
 * </ul>
 *
 * The list of public methods (including inherited ones) that are exercised:
 *
 * <pre>
 * // Constructors
 * CompactCILinkedSet()
 * CompactCILinkedSet(Collection<E> other)
 *
 * // Inherited from CompactSet / Set
 * int size()
 * boolean isEmpty()
 * boolean contains(Object o)
 * boolean add(E e)
 * boolean remove(Object o)
 * void clear()
 * boolean containsAll(Collection<?> c)
 * boolean addAll(Collection<? extends E> c)
 * boolean retainAll(Collection<?> c)
 * boolean removeAll(Collection<?> c)
 * Iterator<E> iterator()
 * Object[] toArray()
 * <T> T[] toArray(T[] a)
 * boolean equals(Object o)
 * int hashCode()
 * String toString()
 * </pre>
 */
public class CompactCILinkedSetTest {

    /* -------------------------------------------------
     *  Constructor tests
     * ------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size of new set should be 0", 0, set.size());
    }

    @Test
    public void testConstructorWithCollectionCopiesElements() {
        List<String> source = Arrays.asList("Apple", "Banana", "Cherry");
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);
        assertEquals("Set should contain all source elements", source.size(), set.size());
        for (String s : source) {
            assertTrue("Set should contain element " + s, set.contains(s));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrowsNPE() {
        new CompactCILinkedSet<String>(null);
    }

    /* -------------------------------------------------
     *  Basic Set operations – case‑insensitive behaviour
     * ------------------------------------------------- */

    @Test
    public void testAddAndContainsAreCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue(set.add("Apple"));
        assertTrue("Contains should be case‑insensitive (APPLE)", set.contains("APPLE"));
        assertTrue("Contains should be case‑insensitive (apple)", set.contains("apple"));
    }

    @Test
    public void testAddingDuplicateValuesWithDifferentCaseDoesNotIncreaseSize() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue(set.add("Apple"));
        assertFalse("Adding duplicate (different case) should return false", set.add("APPLE"));
        assertEquals("Size should be 1 after adding duplicate case‑variant", 1, set.size());
    }

    @Test
    public void testRemoveIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("Banana");
        assertTrue("Remove with different case should succeed", set.remove("BANANA"));
        assertTrue("Set should be empty after removal", set.isEmpty());
    }

    @Test
    public void testClearEmptiesSet() {
        CompactCILinkedSet<Integer> set = new CompactCILinkedSet<>();
        set.add(1);
        set.add(2);
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, set.size());
    }

    /* -------------------------------------------------
     *  Collection‑wide operations
     * ------------------------------------------------- */

    @Test
    public void testAddAllPreservesCaseInsensitivityAndIgnoresDuplicates() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        List<String> toAdd = Arrays.asList("Dog", "cat", "DOG", "Cat");
        assertTrue(set.addAll(toAdd));
        assertEquals("Only two distinct case‑insensitive values should be stored", 2, set.size());
        assertTrue(set.contains("dog"));
        assertTrue(set.contains("CAT"));
    }

    @Test
    public void testContainsAllIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));
        List<String> query = Arrays.asList("ONE", "two");
        assertTrue("containsAll should be case‑insensitive", set.containsAll(query));
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElementsCaseInsensitively() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("Alpha", "Beta", "Gamma"));
        List<String> toRetain = Arrays.asList("ALPHA", "gamma");
        assertTrue(set.retainAll(toRetain));
        assertEquals(2, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("GAMMA"));
        assertFalse(set.contains("Beta"));
    }

    @Test
    public void testRemoveAllWorksCaseInsensitively() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("Red", "Green", "Blue"));
        List<String> toRemove = Arrays.asList("GREEN", "blue");
        assertTrue(set.removeAll(toRemove));
        assertEquals(1, set.size());
        assertTrue(set.contains("RED"));
        assertFalse(set.contains("Green"));
        assertFalse(set.contains("Blue"));
    }

    /* -------------------------------------------------
     *  Iterator & order preservation (insertion order)
     * ------------------------------------------------- */

    @Test
    public void testIterationPreservesInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        List<String> input = Arrays.asList("first", "second", "third");
        set.addAll(input);
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals("Iteration order should match insertion order", input, iterated);
    }

    @Test
    public void testToArrayMatchesInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"a", "b", "c"}, arr);
    }

    @Test
    public void testToTypedArrayMatchesInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("x", "y"));
        String[] arr = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"x", "y"}, arr);
    }

    /* -------------------------------------------------
     *  Equality, hashCode and toString sanity checks
     * ------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeAreConsistent() {
        CompactCILinkedSet<String> set1 = new CompactCILinkedSet<>();
        CompactCILinkedSet<String> set2 = new CompactCILinkedSet<>();
        set1.addAll(Arrays.asList("One", "Two"));
        set2.addAll(Arrays.asList("ONE", "two"));
        assertEquals("Sets with same logical elements should be equal", set1, set2);
        assertEquals("Hash codes of equal sets must match", set1.hashCode(), set2.hashCode());
    }

    @Test
    public void testToStringContainsElements() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("A", "B"));
        String s = set.toString();
        assertTrue("toString should contain element A", s.contains("A"));
        assertTrue("toString should contain element B", s.contains("B"));
    }
}

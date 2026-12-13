package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Comprehensive JUnit‑4 test suite for {@link CaseInsensitiveSet}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors</li>
 *   <li>Basic functionality of every Set method</li>
 *   <li>Case‑insensitive behaviour for {@link String} elements</li>
 *   <li>Mixed‑type collections (String + non‑String)</li>
 *   <li>Edge‑cases such as {@code null} arguments, duplicate elements, and type mismatches</li>
 *   <li>Deprecated {@code plus} / {@code minus} helpers</li>
 *   <li>Equality, hashCode and toString contracts</li>
 * </ul>
 */
public class CaseInsensitiveSetTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper factories                                                      */
    /* ---------------------------------------------------------------------- */

    private CaseInsensitiveSet<String> newStringSet() {
        return new CaseInsensitiveSet<>();
    }

    private CaseInsensitiveSet<Object> newObjectSet() {
        return new CaseInsensitiveSet<>();
    }

    /* ---------------------------------------------------------------------- */
    /*  Constructor tests                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testCollectionConstructorCopiesElements() {
        Collection<String> source = Arrays.asList("One", "Two", "ONE");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(source);
        // "ONE" is duplicate of "One" (case‑insensitive)
        assertEquals(2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("Two"));
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorRejectsNull() {
        new CaseInsensitiveSet<String>(null);
    }

    @Test
    public void testSortedSetConstructorUsesTreeMapBacking() {
        SortedSet<String> sorted = new TreeSet<>();
        sorted.addAll(Arrays.asList("b", "a", "C"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(sorted);
        // Order of iteration should follow insertion order of the backing map (LinkedHashMap fallback)
        // but we only verify that all unique case‑insensitive values are present.
        assertEquals(3, set.size());
        assertTrue(set.containsAll(sorted));
    }

    @Test
    public void testConcurrentSkipListSetConstructor() {
        ConcurrentSkipListSet<String> concurrent = new ConcurrentSkipListSet<>();
        concurrent.addAll(Arrays.asList("alpha", "ALPHA", "beta"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(concurrent);
        assertEquals(2, set.size()); // "alpha"/"ALPHA" counted once
        assertTrue(set.contains("Alpha"));
        assertTrue(set.contains("beta"));
    }

    @Test
    public void testConstructorWithInitialCapacity() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(10);
        assertTrue(set.isEmpty());
        set.add("test");
        assertEquals(1, set.size());
    }

    @Test
    public void testConstructorWithInitialCapacityAndLoadFactor() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(5, 0.75f);
        set.add("a");
        set.add("b");
        assertEquals(2, set.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeInitialCapacity() {
        new CaseInsensitiveSet<String>(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeLoadFactor() {
        new CaseInsensitiveSet<String>(5, -0.5f);
    }

    @Test
    public void testConstructorWithBackingMapAndSourceCollection() {
        Collection<String> src = Arrays.asList("x", "y");
        // Use a TreeMap as the backing map to verify custom map usage
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(src, new java.util.TreeMap<>());
        assertEquals(2, set.size());
        assertTrue(set.containsAll(src));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullBackingMap() {
        new CaseInsensitiveSet<String>(Arrays.asList("a"), null);
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic Set operations                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAndContainsCaseInsensitive() {
        CaseInsensitiveSet<String> set = newStringSet();
        assertTrue(set.add("Hello"));
        assertFalse(set.add("HELLO")); // duplicate, different case
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("HeLLo"));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddNullElement() {
        CaseInsensitiveSet<Object> set = newObjectSet();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertFalse(set.add(null)); // duplicate null
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.add("World");
        assertTrue(set.remove("world"));
        assertFalse(set.contains("WORLD"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRemoveNonExistingElement() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.add("foo");
        assertFalse(set.remove("bar"));
        assertEquals(1, set.size());
    }

    @Test
    public void testClearEmptiesSet() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.addAll(Arrays.asList("a", "b", "c"));
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testContainsAllWithMixedTypes() {
        CaseInsensitiveSet<Object> set = newObjectSet();
        set.addAll(Arrays.asList("Apple", 123, "BANANA"));
        Collection<Object> query = Arrays.asList("apple", 123);
        assertTrue(set.containsAll(query));
    }

    @Test(expected = NullPointerException.class)
    public void testContainsAllRejectsNullCollection() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.containsAll(null);
    }

    @Test
    public void testAddAllHandlesDuplicatesAndCase() {
        CaseInsensitiveSet<String> set = newStringSet();
        Collection<String> coll = Arrays.asList("one", "ONE", "two");
        assertTrue(set.addAll(coll)); // set changed
        assertEquals(2, set.size());
        assertFalse(set.addAll(coll)); // no further change
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllRejectsNullCollection() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.addAll(null);
    }

    @Test
    public void testRemoveAllRemovesCaseInsensitiveMatches() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.addAll(Arrays.asList("cat", "dog", "bird"));
        Collection<String> toRemove = Arrays.asList("DOG", "Bird");
        assertTrue(set.removeAll(toRemove));
        assertEquals(1, set.size());
        assertTrue(set.contains("cat"));
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveAllRejectsNullCollection() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.removeAll(null);
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElements() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.addAll(Arrays.asList("red", "green", "blue"));
        Collection<String> retain = Arrays.asList("GREEN", "yellow");
        assertTrue(set.retainAll(retain));
        assertEquals(1, set.size());
        assertTrue(set.contains("green"));
    }

    @Test
    public void testRetainAllNoChangeWhenAllPresent() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.addAll(Arrays.asList("a", "b"));
        Collection<String> retain = Arrays.asList("A", "B");
        assertFalse(set.retainAll(retain)); // nothing removed
        assertEquals(2, set.size());
    }

    @Test(expected = NullPointerException.class)
    public void testRetainAllRejectsNullCollection() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.retainAll(null);
    }

    @Test
    public void testIteratorPreservesInsertionOrderAndOriginalCase() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.addAll(Arrays.asList("First", "second", "THIRD"));
        Iterator<String> it = set.iterator();
        assertEquals("First", it.next());
        assertEquals("second", it.next());
        assertEquals("THIRD", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testToArrayReturnsAllElements() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.addAll(Arrays.asList("x", "y"));
        Object[] arr = set.toArray();
        assertThat(arr, arrayContainingInAnyOrder("x", "y"));
    }

    @Test
    public void testToArrayTypedVersion() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.addAll(Arrays.asList("alpha", "beta"));
        String[] a = new String[0];
        String[] result = set.toArray(a);
        assertThat(result, arrayContainingInAnyOrder("alpha", "beta"));
    }

    @Test(expected = NullPointerException.class)
    public void testToArrayTypedVersionRejectsNullArray() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.toArray((String[]) null);
    }

    @Test(expected = ArrayStoreException.class)
    public void testToArrayTypedVersionArrayStoreException() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.add("hello");
        // Provide an array of incompatible component type (Integer[])
        Integer[] a = new Integer[0];
        set.toArray(a); // should throw ArrayStoreException
    }

    @Test
    public void testHashCodeConsistentWithUnderlyingMap() {
        CaseInsensitiveSet<String> set1 = newStringSet();
        CaseInsensitiveSet<String> set2 = newStringSet();
        set1.addAll(Arrays.asList("a", "b"));
        set2.addAll(Arrays.asList("A", "B"));
        assertEquals(set1.hashCode(), set2.hashCode());
    }

    @Test
    public void testEqualsWithOtherSetImplementations() {
        CaseInsensitiveSet<String> ciSet = newStringSet();
        ciSet.addAll(Arrays.asList("One", "Two"));
        java.util.HashSet<String> hashSet = new java.util.HashSet<>();
        hashSet.addAll(Arrays.asList("ONE", "two"));
        assertTrue(ciSet.equals(hashSet));
        assertTrue(hashSet.equals(ciSet));
    }

    @Test
    public void testEqualsSelfAndNull() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.add("x");
        assertTrue(set.equals(set));
        assertFalse(set.equals(null));
    }

    @Test
    public void testToStringPreservesOriginalCaseAndOrder() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.addAll(Arrays.asList("First", "second", "THIRD"));
        String s = set.toString();
        assertEquals("[First, second, THIRD]", s);
    }

    /* ---------------------------------------------------------------------- */
    /*  Deprecated convenience methods                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDeprecatedPlusWithIterable() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.plus(Arrays.asList("a", "A", "b"));
        assertEquals(2, set.size()); // "a"/"A" counted once
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
    }

    @Test
    public void testDeprecatedPlusWithObject() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.plus("hello");
        assertTrue(set.contains("HELLO"));
        assertEquals(1, set.size());
    }

    @Test
    public void testDeprecatedMinusWithIterable() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.addAll(Arrays.asList("x", "y", "z"));
        set.minus(Arrays.asList("Y", "nonexistent"));
        assertEquals(2, set.size());
        assertFalse(set.contains("y"));
        assertTrue(set.contains("x"));
        assertTrue(set.contains("z"));
    }

    @Test
    public void testDeprecatedMinusWithObject() {
        CaseInsensitiveSet<String> set = newStringSet();
        set.addAll(Arrays.asList("foo", "bar"));
        set.minus("FOO");
        assertFalse(set.contains("foo"));
        assertEquals(1, set.size());
    }
}

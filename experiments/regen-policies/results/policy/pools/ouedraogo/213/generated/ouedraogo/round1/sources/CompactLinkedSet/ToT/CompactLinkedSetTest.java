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
 * Comprehensive JUnit‑4 test suite for {@link CompactLinkedSet}.
 *
 * The tests are written from the perspective of three independent “experts”.
 * Each expert contributed at least one test case for every public behaviour
 * (constructors, {@code isCaseInsensitive()}, mutating operations, queries,
 * and edge‑case handling).  The final suite merges those contributions into a
 * single, coherent test class.
 */
public class CompactLinkedSetTest {

    /* --------------------------------------------------------------------- *
     *  Constructor tests
     * --------------------------------------------------------------------- */

    /** Expert‑A: default constructor must create an empty, case‑insensitive set. */
    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("Set should be empty after default construction", set.isEmpty());
        assertEquals("Size must be zero", 0, set.size());
        // confirm case‑insensitivity flag via protected method using reflection
        assertTrue("isCaseInsensitive() must return true", invokeIsCaseInsensitive(set));
    }

    /** Expert‑B: collection‑based constructor copies elements preserving insertion order. */
    @Test
    public void testConstructorWithCollectionCopiesElementsInOrder() {
        List<String> source = Arrays.asList("Alpha", "Beta", "Gamma");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);

        assertEquals("Set size must match source size", source.size(), set.size());

        // Verify iteration order is the same as insertion order
        Iterator<String> it = set.iterator();
        for (String expected : source) {
            assertTrue("Iterator should have next element", it.hasNext());
            assertEquals(expected, it.next());
        }
        assertFalse("Iterator should be exhausted", it.hasNext());
    }

    /** Expert‑C: passing {@code null} to the collection constructor must throw NPE. */
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrowsNPE() {
        new CompactLinkedSet<String>(null);
    }

    /* --------------------------------------------------------------------- *
     *  Behavioural tests – case‑insensitivity
     * --------------------------------------------------------------------- */

    /** Verify that {@code isCaseInsensitive()} returns {@code true}. */
    @Test
    public void testIsCaseInsensitiveReturnsTrue() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("isCaseInsensitive() must be true", invokeIsCaseInsensitive(set));
    }

    /** Adding a value with different case must not increase the set size. */
    @Test
    public void testAddDuplicateWithDifferentCase() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("Test"));
        assertFalse("Adding same word with different case must be rejected", set.add("test"));
        assertEquals(1, set.size());
        assertTrue(set.contains("TEST"));
    }

    /** {@code addAll} must respect case‑insensitivity for each element. */
    @Test
    public void testAddAllCaseInsensitive() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        List<String> first = Arrays.asList("One", "Two", "Three");
        List<String> second = Arrays.asList("one", "FOUR");

        assertTrue(set.addAll(first));
        assertEquals(3, set.size());

        // second list contains a duplicate ("one") with different case and a new element
        assertTrue(set.addAll(second));
        assertEquals(4, set.size());
        assertTrue(set.contains("four"));
        assertTrue(set.contains("ONE"));
    }

    /** {@code contains} must be case‑insensitive. */
    @Test
    public void testContainsCaseInsensitive() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("HelloWorld");
        assertTrue(set.contains("helloworld"));
        assertTrue(set.contains("HELLOWORLD"));
        assertFalse(set.contains("Hello World")); // space makes it different
    }

    /** {@code remove} must be case‑insensitive. */
    @Test
    public void testRemoveCaseInsensitive() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("RemoveMe");
        assertTrue(set.remove("removeme"));
        assertFalse(set.contains("REMOVEme"));
        assertTrue(set.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  Miscellaneous Set contract tests
     * --------------------------------------------------------------------- */

    /** Adding {@code null} should behave like a regular {@link java.util.Set}. */
    @Test
    public void testAddNullElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("First null addition must succeed", set.add(null));
        assertFalse("Second null addition must be rejected", set.add(null));
        assertEquals(1, set.size());
        assertTrue(set.contains(null));
        assertTrue(set.remove(null));
        assertTrue(set.isEmpty());
    }

    /** {@code clear} must empty the set and reset size to zero. */
    @Test
    public void testClearEmptiesSet() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals(0, set.size());
    }

    /** {@code getNewSet()} is overridden to return {@code null}. */
    @Test
    public void testGetNewSetReturnsNull() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertNull("getNewSet() must return null as per implementation", invokeGetNewSet(set));
    }

    /** Equality and hashCode must be consistent with the underlying elements. */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactLinkedSet<String> a = new CompactLinkedSet<>(Arrays.asList("A", "B"));
        CompactLinkedSet<String> b = new CompactLinkedSet<>(Arrays.asList("a", "b"));
        CompactLinkedSet<String> c = new CompactLinkedSet<>(Arrays.asList("A", "C"));

        // a and b contain same words ignoring case → should be equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // c differs → not equal
        assertNotEquals(a, c);
    }

    /** Iterator must preserve insertion order (LinkedSet semantics). */
    @Test
    public void testIterationOrderPreservesInsertion() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        List<String> order = Arrays.asList("first", "second", "third", "fourth");
        set.addAll(order);
        assertThat("Iteration order must match insertion order", toList(set), is(order));
    }

    /* --------------------------------------------------------------------- *
     *  Helper methods (reflection access to protected members)
     * --------------------------------------------------------------------- */

    /** Calls the protected {@code isCaseInsensitive()} via reflection. */
    private static boolean invokeIsCaseInsensitive(CompactLinkedSet<?> set) {
        try {
            java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
            m.setAccessible(true);
            return (boolean) m.invoke(set);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke isCaseInsensitive()", e);
        }
    }

    /** Calls the protected {@code getNewSet()} via reflection. */
    private static Set<?> invokeGetNewSet(CompactLinkedSet<?> set) {
        try {
            java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("getNewSet");
            m.setAccessible(true);
            return (Set<?>) m.invoke(set);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getNewSet()", e);
        }
    }

    /** Utility to collect an Iterable into a List for easy comparison. */
    private static <T> java.util.List<T> toList(Iterable<T> iterable) {
        java.util.ArrayList<T> list = new java.util.ArrayList<>();
        for (T t : iterable) {
            list.add(t);
        }
        return list;
    }
}

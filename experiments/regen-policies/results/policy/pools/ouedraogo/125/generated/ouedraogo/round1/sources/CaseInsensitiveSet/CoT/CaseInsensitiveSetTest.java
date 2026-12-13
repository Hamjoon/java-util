package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CaseInsensitiveSetTest {

    /** -----------------------------------------------------------------------
     *  1. List of public methods (including constructors) extracted from the class
     *  -----------------------------------------------------------------------
     *
     *  Constructors
     *  -----------------
     *  CaseInsensitiveSet()
     *  CaseInsensitiveSet(Collection<? extends E> collection)
     *  CaseInsensitiveSet(Collection<? extends E> source, Map backingMap)
     *  CaseInsensitiveSet(int initialCapacity)
     *  CaseInsensitiveSet(int initialCapacity, float loadFactor)
     *
     *  Instance methods
     *  -----------------
     *  int               hashCode()
     *  boolean           equals(Object other)
     *  int               size()
     *  boolean           isEmpty()
     *  boolean           contains(Object o)
     *  Iterator<E>       iterator()
     *  Object[]          toArray()
     *  <T> T[]           toArray(T[] a)
     *  boolean           add(E e)
     *  boolean           remove(Object o)
     *  boolean           containsAll(Collection<?> c)
     *  boolean           addAll(Collection<? extends E> c)
     *  boolean           retainAll(Collection<?> c)
     *  boolean           removeAll(Collection<?> c)
     *  void              clear()
     *  @Deprecated Set<E> minus(Iterable<E> removeMe)
     *  @Deprecated Set<E> minus(E removeMe)
     *  @Deprecated Set<E> plus(Iterable<E> right)
     *  @Deprecated Set<E> plus(Object right)
     *  String            toString()
     */

    /** -----------------------------------------------------------------------
     *  2. Basic functionality tests for each public method
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testDefaultConstructorAndAddContains() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());

        assertTrue(set.add("Hello"));
        assertFalse(set.add("HELLO"));               // duplicate, case‑insensitive
        assertTrue(set.contains("hello"));            // case‑insensitive contains
        assertEquals(1, set.size());

        assertTrue(set.remove("HeLLo"));
        assertFalse(set.contains("hello"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddNonStringElementsAndMixedTypes() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Apple"));
        assertTrue(set.add(123));
        assertFalse(set.add("apple"));               // duplicate string (case‑insensitive)
        assertTrue(set.contains(123));
        assertTrue(set.contains("APPLE"));
        assertEquals(2, set.size());
    }

    @Test
    public void testIteratorOrderPreservesInsertion() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("First");
        set.add("Second");
        set.add("third");

        Iterator<String> it = set.iterator();
        assertEquals("First", it.next());
        assertEquals("Second", it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testToArrayAndToArrayTyped() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("A");
        set.add("B");

        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"A", "B"}, arr);

        String[] typed = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"A", "B"}, typed);
    }

    @Test
    public void testEqualsAndHashCode() {
        CaseInsensitiveSet<String> s1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> s2 = new CaseInsensitiveSet<>();

        s1.add("One");
        s1.add("Two");

        s2.add("ONE");
        s2.add("two");

        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void testContainsAllAddAll() {
        List<String> list = Arrays.asList("Alpha", "beta", "GAMMA");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.addAll(list));
        assertTrue(set.containsAll(Arrays.asList("ALPHA", "Beta")));
        assertFalse(set.isEmpty());
        assertEquals(3, set.size());
    }

    @Test
    public void testRetainAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("A", "B", "C"));
        boolean changed = set.retainAll(Arrays.asList("b", "c", "d"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("B"));
        assertTrue(set.contains("c"));
        assertFalse(set.contains("A"));
    }

    @Test
    public void testRemoveAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("X", "Y", "Z"));
        boolean changed = set.removeAll(Arrays.asList("y", "nonexistent"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertFalse(set.contains("Y"));
    }

    @Test
    public void testClear() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testDeprecatedPlusMinusMethods() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.plus("Hello");
        set.plus(Arrays.asList("world", "HELLO")); // "HELLO" duplicate
        assertEquals(2, set.size());
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("world"));

        set.minus("WORLD");
        assertEquals(1, set.size());
        assertFalse(set.contains("world"));
    }

    @Test
    public void testToStringRepresentation() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("Two");
        String s = set.toString();
        assertThat(s, startsWith("["));
        assertThat(s, endsWith("]"));
        assertThat(s, containsString("One"));
        assertThat(s, containsString("Two"));
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     *  -----------------------------------------------------------------------
     */

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrows() {
        new CaseInsensitiveSet<String>((Collection<String>) null);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionAndMapThrows() {
        new CaseInsensitiveSet<String>((Collection<String>) null, new HashMap<>());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMapThrows() {
        List<String> list = Arrays.asList("a");
        new CaseInsensitiveSet<String>(list, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeInitialCapacityThrows() {
        new CaseInsensitiveSet<String>(-5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeInitialCapacityWithLoadFactorThrows() {
        new CaseInsensitiveSet<String>(-1, 0.75f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testZeroOrNegativeLoadFactorThrows() {
        new CaseInsensitiveSet<String>(10, 0.0f);
    }

    @Test
    public void testAddNullElementBehavior() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        try {
            set.add(null);
            // If the underlying map allows null, the set size should become 1.
            // The library’s CaseInsensitiveMap does not permit null keys, so we expect an NPE.
            fail("Expected NullPointerException when adding null");
        } catch (NullPointerException | IllegalArgumentException e) {
            // Expected – behaviour depends on underlying map implementation.
        }
    }

    @Test(expected = NullPointerException.class)
    public void testContainsNullThrows() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.contains(null);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveNullThrows() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.remove(null);
    }

    @Test(expected = NullPointerException.class)
    public void testContainsAllNullCollectionThrows() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.containsAll(null);
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllNullCollectionThrows() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(null);
    }

    @Test(expected = NullPointerException.class)
    public void testRetainAllNullCollectionThrows() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.retainAll(null);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveAllNullCollectionThrows() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.removeAll(null);
    }

    @Test(expected = NullPointerException.class)
    public void testToArrayWithNullArgumentThrows() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.toArray((String[]) null);
    }

    @Test(expected = ArrayStoreException.class)
    public void testToArrayWithIncompatibleArrayThrows() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("test");
        // Attempt to store a String into an Integer[] – should trigger ArrayStoreException
        set.toArray(new Integer[1]);
    }

    @Test
    public void testConstructionFromCollectionPreservesCaseAndOrder() {
        List<String> src = new ArrayList<>();
        src.add("First");
        src.add("second");
        src.add("FIRST");   // duplicate, case‑insensitive

        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(src);
        assertEquals(2, set.size());
        assertTrue(set.contains("first"));
        assertTrue(set.contains("SECOND"));
        // Order should be insertion order of the first occurrence
        Iterator<String> it = set.iterator();
        assertEquals("First", it.next());
        assertEquals("second", it.next());
    }

    @Test
    public void testConstructionWithCustomBackingMap() {
        Map<String, Object> backing = new HashMap<>();
        List<String> src = Arrays.asList("A", "b");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(src, backing);
        assertSame(backing, getInternalMap(set));
        assertEquals(2, set.size());
    }

    // Helper to expose the private 'map' field via reflection for the custom‑map test.
    @SuppressWarnings("unchecked")
    private static <E> Map<E, Object> getInternalMap(CaseInsensitiveSet<E> set) {
        try {
            java.lang.reflect.Field f = CaseInsensitiveSet.class.getDeclaredField("map");
            f.setAccessible(true);
            return (Map<E, Object>) f.get(set);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

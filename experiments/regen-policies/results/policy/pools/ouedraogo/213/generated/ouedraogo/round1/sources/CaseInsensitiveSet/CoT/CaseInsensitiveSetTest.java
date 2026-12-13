package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class CaseInsensitiveSetTest {

    /* ----------------------------------------------------------------------
     *  List of public constructors and methods (extracted from the class)
     * ---------------------------------------------------------------------- */
    // Constructors
    // CaseInsensitiveSet()
    // CaseInsensitiveSet(Collection<? extends E> collection)
    // CaseInsensitiveSet(Collection<? extends E> source, Map backingMap)
    // CaseInsensitiveSet(int initialCapacity)
    // CaseInsensitiveSet(int initialCapacity, float loadFactor)

    // Instance methods
    // int hashCode()
    // boolean equals(Object other)
    // int size()
    // boolean isEmpty()
    // boolean contains(Object o)
    // Iterator<E> iterator()
    // Object[] toArray()
    // <T> T[] toArray(T[] a)
    // boolean add(E e)
    // boolean remove(Object o)
    // boolean containsAll(Collection<?> c)
    // boolean addAll(Collection<? extends E> c)
    // boolean retainAll(Collection<?> c)
    // boolean removeAll(Collection<?> c)
    // void clear()
    // @Deprecated Set<E> minus(Iterable<E> removeMe)
    // @Deprecated Set<E> minus(E removeMe)
    // @Deprecated Set<E> plus(Iterable<E> right)
    // @Deprecated Set<E> plus(Object right)
    // String toString()

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorAndBasicAddContains() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());

        assertTrue(set.add("Hello"));
        assertFalse(set.add("Hello")); // duplicate, same case
        assertFalse(set.add("HELLO")); // duplicate, different case

        assertEquals(1, set.size());
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("HELLO"));
        assertFalse(set.contains("World"));
    }

    @Test
    public void testMixedTypes() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Apple"));
        assertTrue(set.add(123));
        assertFalse(set.add("apple")); // case‑insensitive duplicate of "Apple"

        assertEquals(2, set.size());
        assertTrue(set.contains(123));
        assertTrue(set.contains("APPLE"));
    }

    @Test
    public void testIteratorOrderPreserved() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("first");
        set.add("second");
        set.add("THIRD");

        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("THIRD", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testToArray() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("a");
        set.add("B");
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"a", "B"}, arr);
    }

    @Test
    public void testToArrayWithTypedArray() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("x");
        set.add("Y");
        String[] a = new String[0];
        String[] result = set.toArray(a);
        assertArrayEquals(new String[]{"x", "Y"}, result);
    }

    @Test
    public void testAddAll() {
        List<String> list = Arrays.asList("One", "two", "ONE");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.addAll(list)); // should add "One" and "two"
        assertEquals(2, set.size());
        assertTrue(set.contains("ONE"));
        assertTrue(set.contains("Two"));
    }

    @Test
    public void testContainsAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("alpha", "BETA"));
        assertTrue(set.containsAll(Arrays.asList("ALPHA", "beta")));
        assertFalse(set.containsAll(Arrays.asList("alpha", "gamma")));
    }

    @Test
    public void testRemove() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("foo", "Bar"));
        assertTrue(set.remove("FOO"));
        assertFalse(set.contains("foo"));
        assertEquals(1, set.size());
        assertTrue(set.remove("bar"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRetainAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(set.retainAll(Arrays.asList("B", "C", "d")));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("b", "c")));
        assertFalse(set.contains("a"));
    }

    @Test
    public void testRemoveAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        assertTrue(set.removeAll(Arrays.asList("Y", "Z", "w")));
        assertEquals(1, set.size());
        assertTrue(set.contains("x"));
    }

    @Test
    public void testClear() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("p", "q"));
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testDeprecatedPlusMinus() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.plus("hello");
        assertTrue(set.contains("HELLO"));
        set.minus("HeLLo");
        assertFalse(set.contains("hello"));
    }

    @Test
    public void testToStringRepresentation() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two"));
        String s = set.toString();
        assertThat(s, containsString("One"));
        assertThat(s, containsString("Two"));
        assertThat(s, startsWith("["));
        assertThat(s, endsWith("]"));
    }

    @Test
    public void testEqualsAndHashCode() {
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.addAll(Arrays.asList("a", "B"));
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.addAll(Arrays.asList("A", "b"));
        assertEquals(set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());

        // Different content
        set2.add("c");
        assertNotEquals(set1, set2);
    }

    @Test
    public void testEqualsWithNonSet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("x");
        assertFalse(set.equals("not a set"));
    }

    @Test
    public void testEqualsWithSelf() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("self");
        assertTrue(set.equals(set));
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorNullCollection() {
        new CaseInsensitiveSet<String>((Collection<String>) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeInitialCapacity() {
        new CaseInsensitiveSet<String>(-5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidLoadFactor() {
        new CaseInsensitiveSet<String>(10, 0.0f);
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllNullCollection() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(null);
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllCollectionWithNullElement() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> list = new ArrayList<>();
        list.add(null);
        set.addAll(list);
    }

    @Test(expected = NullPointerException.class)
    public void testContainsAllNullCollection() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.containsAll(null);
    }

    @Test(expected = NullPointerException.class)
    public void testRetainAllNullCollection() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.retainAll(null);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveAllNullCollection() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.removeAll(null);
    }

    @Test(expected = NullPointerException.class)
    public void testToArrayWithNullArray() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.toArray((String[]) null);
    }

    @Test(expected = ArrayStoreException.class)
    public void testToArrayWithIncompatibleArray() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("test");
        // Trying to store Strings into an Integer[] should trigger ArrayStoreException
        Integer[] intArray = new Integer[1];
        set.toArray(intArray);
    }

    @Test
    public void testAddNullElement() {
        // The underlying CaseInsensitiveMap permits null keys (LinkedHashMap does),
        // so the set should accept null as a distinct element.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // Adding null again should not change the set
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveNullElement() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add(null);
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testConstructorWithBackingMap() {
        Map<Object, Object> backing = new CaseInsensitiveMap<>(5);
        List<String> source = Arrays.asList("Alpha", "beta");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(source, backing);
        assertEquals(2, set.size());
        assertTrue(set.contains("ALPHA"));
        assertTrue(set.contains("BETA"));
        // Ensure the provided map is indeed the backing map (by mutating it directly)
        backing.put("GAMMA", new Object());
        assertTrue(set.contains("gamma"));
    }

    @Test
    public void testConstructorFromSortedSetUsesTreeMap() {
        SortedSet<String> sorted = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        sorted.addAll(Arrays.asList("c", "a", "b"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(sorted);
        // TreeMap iteration order is sorted; verify order is alphabetical
        Iterator<String> it = set.iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }
}

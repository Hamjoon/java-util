package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class CaseInsensitiveSetTest {

    /* ---------------------------------------------------------------------- */
    /*  1. List of public constructors and methods (signatures)                */
    /* ---------------------------------------------------------------------- */
    // Constructors
    // CaseInsensitiveSet()
    // CaseInsensitiveSet(Collection<? extends E> collection)
    // CaseInsensitiveSet(Collection<? extends E> source, Map backingMap)
    // CaseInsensitiveSet(int initialCapacity)
    // CaseInsensitiveSet(int initialCapacity, float loadFactor)

    // Methods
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
    // Set<E> minus(Iterable<E> removeMe)          // @Deprecated
    // Set<E> minus(E removeMe)                    // @Deprecated
    // Set<E> plus(Iterable<E> right)              // @Deprecated
    // Set<E> plus(Object right)                   // @Deprecated
    // String toString()

    /* ---------------------------------------------------------------------- */
    /*  2. Basic functionality tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorAndAddContains() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        assertTrue(set.add("Hello"));
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());

        // Adding same value (case‑sensitive) should not increase size
        assertFalse(set.add("Hello"));
        assertEquals(1, set.size());

        // Case‑insensitive duplicate should also be ignored
        assertFalse(set.add("hello"));
        assertEquals(1, set.size());

        assertTrue(set.contains("HELLO"));
        assertTrue(set.contains("Hello"));
        assertTrue(set.contains("hello"));
    }

    @Test
    public void testAddNullElement() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        // The underlying map permits a null key; the set should treat it like any other element
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // Adding another null should not change size
        assertFalse(set.add(null));
        assertEquals(1, set.size());

        // Removing null works
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRemoveNonExistingElement() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("A");
        assertFalse(set.remove("B")); // not present
        assertEquals(1, set.size());
    }

    @Test
    public void testAddAllAndContainsAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> list = Arrays.asList("One", "Two", "THREE");
        assertTrue(set.addAll(list));
        assertEquals(3, set.size());

        // containsAll should be case‑insensitive as well
        List<String> check = Arrays.asList("one", "two", "three");
        assertTrue(set.containsAll(check));
    }

    @Test
    public void testRetainAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("Apple", "Banana", "Cherry"));
        // Retain only banana (different case) and a non‑existing element
        List<String> retain = Arrays.asList("banana", "date");
        assertTrue(set.retainAll(retain));
        assertEquals(1, set.size());
        assertTrue(set.contains("BANANA"));
    }

    @Test
    public void testRemoveAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        assertTrue(set.removeAll(Arrays.asList("Y", "nonexistent")));
        assertEquals(2, set.size());
        assertFalse(set.contains("y"));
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
    public void testIteratorAndToArray() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        Iterator<String> it = set.iterator();
        Set<String> iterated = new HashSet<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")), iterated);

        Object[] array = set.toArray();
        assertEquals(3, array.length);
        assertTrue(Arrays.asList(array).containsAll(Arrays.asList("a", "b", "c")));

        String[] typedArray = set.toArray(new String[0]);
        assertEquals(3, typedArray.length);
        assertTrue(Arrays.asList(typedArray).containsAll(Arrays.asList("a", "b", "c")));
    }

    @Test
    public void testEqualsAndHashCode() {
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();

        set1.addAll(Arrays.asList("One", "Two"));
        set2.addAll(Arrays.asList("ONE", "two"));

        assertEquals(set1, set2);
        assertEquals(set2, set1);
        assertEquals(set1.hashCode(), set2.hashCode());

        // Different content
        set2.add("Three");
        assertNotEquals(set1, set2);
    }

    @Test
    public void testToStringRepresentation() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("alpha", "beta"));
        String s = set.toString();
        // The string should contain the elements in bracket form, order not guaranteed
        assertTrue(s.startsWith("["));
        assertTrue(s.endsWith("]"));
        assertTrue(s.contains("alpha"));
        assertTrue(s.contains("beta"));
    }

    @Test
    public void testDeprecatedMinusAndPlus() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.plus("First");
        set.plus(Arrays.asList("Second", "Third"));
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("first", "second", "third")));

        // minus with element
        set.minus("second");
        assertEquals(2, set.size());
        assertFalse(set.contains("second"));

        // minus with iterable
        set.minus(Arrays.asList("first", "nonexistent"));
        assertEquals(1, set.size());
        assertTrue(set.contains("third"));
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Edge‑case / exception handling tests                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorWithSortedSet() {
        SortedSet<String> sorted = new TreeSet<>(Arrays.asList("a", "b"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(sorted);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("A", "B")));
    }

    @Test
    public void testConstructorWithConcurrentSkipListSet() {
        ConcurrentSkipListSet<String> concurrentSet = new ConcurrentSkipListSet<>();
        concurrentSet.addAll(Arrays.asList("c1", "c2"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(concurrentSet);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("C1", "c2")));
    }

    @Test
    public void testConstructorWithBackingMap() {
        Map<String, Object> backingMap = new ConcurrentSkipListMap<>();
        List<String> source = Arrays.asList("x", "y");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(source, backingMap);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("X", "y")));
        // Verify that the external map is actually used (modifying via set reflects in map)
        set.add("z");
        assertTrue(backingMap.containsKey("z"));
    }

    @Test
    public void testAddAllWithEmptyCollectionReturnsFalse() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>();
        assertFalse(set.addAll(Collections.emptyList()));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRetainAllWithEmptyCollectionClearsSet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b"));
        assertTrue(set.retainAll(Collections.emptyList()));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRemoveAllWithEmptyCollectionDoesNothing() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b"));
        assertFalse(set.removeAll(Collections.emptyList()));
        assertEquals(2, set.size());
    }

    @Test
    public void testContainsAllWithNullElementInCollection() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", null));
        List<String> check = Arrays.asList("A", null);
        assertTrue(set.containsAll(check));
    }

    @Test
    public void testRetainAllWithNullInArgument() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", null));
        // Retain only null
        assertTrue(set.retainAll(Arrays.asList((String) null)));
        assertEquals(1, set.size());
        assertTrue(set.contains(null));
    }

    @Test
    public void testHashCodeWithMixedTypes() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("test");
        set.add(123);
        // Compute expected hash manually
        int expected = StringUtilities.hashCodeIgnoreCase("test") + Integer.valueOf(123).hashCode();
        assertEquals(expected, set.hashCode());
    }

    @Test
    public void testEqualsAgainstNonSetObject() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("a");
        assertFalse(set.equals("not a set"));
    }

    @Test
    public void testEqualsAgainstSelf() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("self");
        assertTrue(set.equals(set));
    }

    @Test
    public void testAddAndRemoveWithDifferentObjectTypes() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("StringOne");
        set.add(42);
        assertTrue(set.contains("stringone"));
        assertTrue(set.contains(42));
        assertTrue(set.remove("STRINGONE"));
        assertFalse(set.contains("StringOne"));
        assertTrue(set.remove(42));
        assertTrue(set.isEmpty());
    }
}

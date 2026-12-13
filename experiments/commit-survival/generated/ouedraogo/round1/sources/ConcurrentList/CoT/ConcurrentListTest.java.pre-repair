package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

/**
 * JUnit‑4 test suite for {@link ConcurrentList}.
 *
 * The tests are organised as follows:
 *
 * 1. **Public method signatures** – extracted from the source class.
 * 2. **Basic functionality tests** – one test per method exercising the
 *    normal/expected behaviour.
 * 3. **Edge‑case / exception tests** – covering null arguments, index
 *    bounds, and the deliberately unsupported operations.
 *
 * All tests use real instances of {@code ConcurrentList}; no mocking or
 * subclassing is performed, as required.
 */
public class ConcurrentListTest {

    /* ---------------------------------------------------------------------- */
    /* 1. Public method signatures (for reference)                           */
    /* ---------------------------------------------------------------------- */
    // Constructors
    //   ConcurrentList()
    //   ConcurrentList(List<E> list)

    // Immutable APIs
    //   boolean equals(Object other)
    //   int hashCode()
    //   String toString()
    //   int size()
    //   boolean isEmpty()
    //   boolean contains(Object o)
    //   boolean containsAll(Collection<?> c)
    //   E get(int index)
    //   int indexOf(Object o)
    //   int lastIndexOf(Object o)
    //   Iterator<E> iterator()
    //   Object[] toArray()
    //   <T> T[] toArray(T[] a)

    // Mutable APIs
    //   boolean add(E e)
    //   boolean addAll(Collection<? extends E> c)
    //   boolean addAll(int index, Collection<? extends E> c)
    //   void add(int index, E element)
    //   E set(int index, E element)
    //   E remove(int index)
    //   boolean remove(Object o)
    //   boolean removeAll(Collection<?> c)
    //   boolean retainAll(Collection<?> c)
    //   void clear()
    //   ListIterator<E> listIterator()

    // Unsupported operations
    //   ListIterator<E> listIterator(int index)   // throws UnsupportedOperationException
    //   List<E> subList(int fromIndex, int toIndex) // throws UnsupportedOperationException

    /* ---------------------------------------------------------------------- */
    /* 2. Basic functionality tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyList() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        assertEquals(0, cl.size());
        assertTrue(cl.isEmpty());
    }

    @Test
    public void testWrappingConstructorReflectsUnderlyingList() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2, 3));
        ConcurrentList<Integer> cl = new ConcurrentList<>(backing);
        assertEquals(3, cl.size());
        assertEquals(Integer.valueOf(2), cl.get(1));

        // Mutate via ConcurrentList and verify backing list changes
        cl.add(4);
        assertEquals(4, backing.size());
        assertEquals(Integer.valueOf(4), backing.get(3));
    }

    @Test
    public void testEqualsAndHashCode() {
        List<String> list1 = new ArrayList<>(Arrays.asList("a", "b"));
        List<String> list2 = new ArrayList<>(Arrays.asList("a", "b"));
        ConcurrentList<String> cl1 = new ConcurrentList<>(list1);
        ConcurrentList<String> cl2 = new ConcurrentList<>(list2);

        assertTrue(cl1.equals(cl2));
        assertEquals(cl1.hashCode(), cl2.hashCode());

        // Different content
        cl2.add("c");
        assertFalse(cl1.equals(cl2));
    }

    @Test
    public void testToString() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(5, 6, 7));
        assertEquals("[5, 6, 7]", cl.toString());
    }

    @Test
    public void testContainsAndContainsAll() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("x", "y", "z"));
        assertTrue(cl.contains("y"));
        assertFalse(cl.contains("a"));

        assertTrue(cl.containsAll(Arrays.asList("x", "z")));
        assertFalse(cl.containsAll(Arrays.asList("x", "a")));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("dup", "a", "dup", "b"));
        assertEquals(0, cl.indexOf("dup"));
        assertEquals(2, cl.lastIndexOf("dup"));
        assertEquals(-1, cl.indexOf("missing"));
    }

    @Test
    public void testIteratorSnapshotBehaviour() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(1, 2, 3));

        Iterator<Integer> it = cl.iterator(); // snapshot at this moment
        cl.add(4); // modify underlying list after iterator creation

        // Iterator should not see the newly added element
        assertThat(it.next(), is(1));
        assertThat(it.next(), is(2));
        assertThat(it.next(), is(3));
        assertFalse(it.hasNext());
    }

    @Test
    public void testToArrayWithoutType() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b"));
        Object[] arr = cl.toArray();
        assertArrayEquals(new Object[]{"a", "b"}, arr);
    }

    @Test
    public void testToArrayWithTypedArray() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("c", "d"));
        String[] dest = new String[2];
        String[] result = cl.toArray(dest);
        assertSame(dest, result);
        assertArrayEquals(new String[]{"c", "d"}, result);
    }

    @Test
    public void testAddAndAddAll() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        assertTrue(cl.add(10));
        assertEquals(1, cl.size());
        assertEquals(Integer.valueOf(10), cl.get(0));

        assertTrue(cl.addAll(Arrays.asList(20, 30)));
        assertEquals(3, cl.size());
        assertEquals(Integer.valueOf(20), cl.get(1));
        assertEquals(Integer.valueOf(30), cl.get(2));
    }

    @Test
    public void testAddAllAtIndex() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(cl.addAll(1, Arrays.asList("x", "y")));
        assertEquals(Arrays.asList("a", "x", "y", "b", "c"), cl);
    }

    @Test
    public void testAddAtIndex() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("first", "second"));
        cl.add(1, "middle");
        assertEquals(Arrays.asList("first", "middle", "second"), cl);
    }

    @Test
    public void testSet() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("old", "value"));
        String previous = cl.set(0, "new");
        assertEquals("old", previous);
        assertEquals("new", cl.get(0));
    }

    @Test
    public void testRemoveByIndexAndByObject() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(5, 6, 7));
        Integer removed = cl.remove(1);
        assertEquals(Integer.valueOf(6), removed);
        assertEquals(2, cl.size());
        assertFalse(cl.contains(6));

        assertTrue(cl.remove(Integer.valueOf(5)));
        assertEquals(1, cl.size());
        assertFalse(cl.contains(5));
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c", "d"));
        assertTrue(cl.removeAll(Arrays.asList("b", "c", "x"))); // x not present
        assertEquals(Arrays.asList("a", "d"), cl);

        assertTrue(cl.retainAll(Collections.singleton("a")));
        assertEquals(Collections.singletonList("a"), cl);
    }

    @Test
    public void testClear() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("one", "two"));
        cl.clear();
        assertTrue(cl.isEmpty());
        assertEquals(0, cl.size());
    }

    @Test
    public void testListIteratorSnapshotBehaviour() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(10, 20, 30));
        ListIterator<Integer> it = cl.listIterator();

        cl.add(40); // modify after iterator creation

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());
        assertEquals(Integer.valueOf(20), it.next());
        assertEquals(Integer.valueOf(30), it.next());
        assertFalse(it.hasNext());
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Edge‑case / Exception tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNullList() {
        new ConcurrentList<>(null);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWithInvalidIndexThrows() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.add("only");
        cl.get(5); // out of range
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetWithInvalidIndexThrows() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.add(1);
        cl.set(-1, 99);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtInvalidIndexThrows() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.add(0, "first");
        // List now has size 1; index 2 is beyond size+1 for add
        cl.add(2, "illegal");
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testRemoveByInvalidIndexThrows() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.add("a");
        cl.remove(10);
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllNullCollectionThrows() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll((Collection<String>) null);
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllAtIndexNullCollectionThrows() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(0, null);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAllAtInvalidIndexThrows() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(5, Arrays.asList("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorWithIndexUnsupported() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.listIterator(0);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSubListUnsupported() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.subList(0, 1);
    }

    @Test
    public void testContainsAllWithNullCollectionThrows() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b"));
        try {
            cl.containsAll(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testRemoveAllWithNullCollectionThrows() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a"));
        try {
            cl.removeAll(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testRetainAllWithNullCollectionThrows() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a"));
        try {
            cl.retainAll(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Helper – make ConcurrentList behave like a normal List for asserts      */
    /* ---------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static <E> java.util.List<E> asList(ConcurrentList<E> cl) {
        // Using reflection-less conversion: iterate and collect.
        java.util.List<E> result = new java.util.ArrayList<>(cl.size());
        for (E e : cl) {
            result.add(e);
        }
        return result;
    }
}

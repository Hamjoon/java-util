package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

/**
 * JUnit‑4 test suite for {@link ConcurrentList}.
 *
 * The tests are organised in four logical groups:
 *
 * 1. **Construction & basic immutables** – verify that the three public constructors behave as documented
 *    and that the read‑only methods (`size`, `isEmpty`, `contains`, …) work for a freshly created list.
 *
 * 2. **Mutable operations** – cover all mutating methods (`add`, `addAll`, `set`, `remove`, …) including normal
 *    usage and edge‑case/error conditions such as out‑of‑bounds indexes or null collections.
 *
 * 3. **Snapshot iterators** – ensure that the iterators returned by {@code iterator()} and {@code listIterator()}
 *    are read‑only snapshots: modifications after the iterator is obtained must not be visible through it.
 *
 * 4. **Unsupported operations** – confirm that the two methods explicitly documented as unsupported throw the
 *    correct {@link UnsupportedOperationException}.
 *
 * The test class deliberately avoids any mocking; all objects are real instances constructed with the
 * public API of {@code ConcurrentList} and Java’s standard collections.
 */
public class ConcurrentListTest {

    /* ----------------------------------------------------------------------
     * 1. Construction & basic immutable APIs
     * ---------------------------------------------------------------------- */

    @Test
    public void testNoArgConstructorCreatesEmptyList() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertEquals("New list should be empty", 0, list.size());
        assertTrue("New list should report isEmpty()", list.isEmpty());
    }

    @Test
    public void testCapacityConstructorCreatesEmptyList() {
        ConcurrentList<Integer> list = new ConcurrentList<>(10);
        assertEquals("Capacity constructor should not pre‑populate the list", 0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    public void testWrappingConstructorCopiesReference() {
        List<String> backing = new ArrayList<>();
        backing.add("a");
        ConcurrentList<String> wrapper = new ConcurrentList<>(backing);
        assertEquals(1, wrapper.size());
        assertEquals("a", wrapper.get(0));

        // Mutate the original list and see the change reflected in the wrapper
        backing.add("b");
        assertEquals(2, wrapper.size());
        assertEquals("b", wrapper.get(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWrappingConstructorRejectsNull() {
        new ConcurrentList<>(null);
    }

    @Test
    public void testEqualsAndHashCode() {
        ConcurrentList<String> list1 = new ConcurrentList<>();
        list1.add("x");
        list1.add("y");

        List<String> javaList = new ArrayList<>();
        javaList.add("x");
        javaList.add("y");

        assertTrue(list1.equals(javaList));
        assertEquals(javaList.hashCode(), list1.hashCode());
    }

    @Test
    public void testToStringReflectsContents() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        assertEquals("[1, 2]", list.toString());
    }

    @Test
    public void testContainsAndContainsAll() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");

        assertTrue(list.contains("alpha"));
        assertFalse(list.contains("gamma"));

        Collection<String> subset = Arrays.asList("alpha", "beta");
        Collection<String> notSubset = Arrays.asList("alpha", "gamma");

        assertTrue(list.containsAll(subset));
        assertFalse(list.containsAll(notSubset));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("dup");
        list.add("single");
        list.add("dup");

        assertEquals(0, list.indexOf("dup"));
        assertEquals(2, list.lastIndexOf("dup"));
        assertEquals(1, list.indexOf("single"));
        assertEquals(-1, list.indexOf("missing"));
    }

    @Test
    public void testToArrayAndTypedToArray() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("one");
        list.add("two");

        Object[] objArray = list.toArray();
        assertArrayEquals(new Object[]{"one", "two"}, objArray);

        String[] typedArray = list.toArray(new String[0]);
        assertArrayEquals(new String[]{"one", "two"}, typedArray);

        // Provide a larger pre‑allocated array – the method should fill it and set the next element to null
        String[] bigger = new String[5];
        String[] result = list.toArray(bigger);
        assertSame(bigger, result);
        assertEquals("one", result[0]);
        assertEquals("two", result[1]);
        assertNull(result[2]); // per ArrayList contract
    }

    /* ----------------------------------------------------------------------
     * 2. Mutable operations – normal usage
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddIncreasesSize() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertTrue(list.add(10));
        assertEquals(1, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
    }

    @Test
    public void testAddNullElement() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.add(null));
        assertEquals(1, list.size());
        assertNull(list.get(0));
    }

    @Test
    public void testAddAtIndex() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("first");
        list.add("third");
        list.add(1, "second"); // insert at index 1
        assertEquals(Arrays.asList("first", "second", "third"), toList(list));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtInvalidIndexThrows() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("only");
        list.add(5, "boom"); // invalid index
    }

    @Test
    public void testAddAllCollection() {
        ConcurrentList<String> list = new ConcurrentList<>();
        Collection<String> toAdd = Arrays.asList("a", "b", "c");
        assertTrue(list.addAll(toAdd));
        assertEquals(3, list.size());
        assertEquals(toAdd, toList(list));
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllNullCollectionThrows() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll((Collection<String>) null);
    }

    @Test
    public void testAddAllAtIndex() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(4);
        List<Integer> toInsert = Arrays.asList(2, 3);
        assertTrue(list.addAll(1, toInsert));
        assertEquals(Arrays.asList(1, 2, 3, 4), toList(list));
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllAtIndexWithNullCollectionThrows() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(0, null);
    }

    @Test
    public void testSetReplacesElement() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("old");
        String previous = list.set(0, "new");
        assertEquals("old", previous);
        assertEquals("new", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetInvalidIndexThrows() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.set(0, "boom");
    }

    @Test
    public void testRemoveByIndex() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        String removed = list.remove(0);
        assertEquals("a", removed);
        assertEquals(1, list.size());
        assertEquals("b", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testRemoveByInvalidIndexThrows() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.remove(0);
    }

    @Test
    public void testRemoveObject() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("keep");
        list.add("delete");
        assertTrue(list.remove("delete"));
        assertFalse(list.contains("delete"));
        assertEquals(1, list.size());

        // Removing a non‑present element returns false
        assertFalse(list.remove("missing"));
    }

    @Test
    public void testRemoveAll() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));
        assertTrue(list.removeAll(Arrays.asList(2, 4, 6)));
        assertEquals(Arrays.asList(1, 3, 5), toList(list));
    }

    @Test
    public void testRetainAll() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b", "c", "d"));
        assertTrue(list.retainAll(Arrays.asList("b", "c", "x")));
        assertEquals(Arrays.asList("b", "c"), toList(list));
    }

    @Test
    public void testClearEmptiesList() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("x", "y"));
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    /* ----------------------------------------------------------------------
     * 3. Snapshot iterator behaviour
     * ---------------------------------------------------------------------- */

    @Test
    public void testIteratorIsSnapshot() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));

        Iterator<Integer> it = list.iterator(); // snapshot at this point
        list.add(4); // modify after iterator obtained

        // The iterator should not see the newly added element
        assertArrayEquals(new Integer[]{1, 2, 3}, iteratorToArray(it));
        assertEquals(4, list.size());
    }

    @Test
    public void testListIteratorIsSnapshot() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b"));

        ListIterator<String> lit = list.listIterator(); // snapshot
        list.add("c");

        assertTrue(lit.hasNext());
        assertEquals("a", lit.next());
        assertEquals("b", lit.next());
        assertFalse(lit.hasNext()); // 'c' is not visible
    }

    /* ----------------------------------------------------------------------
     * 4. Unsupported operations
     * ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorWithIndexUnsupported() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.listIterator(0);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSubListUnsupported() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.subList(0, 0);
    }

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */

    /** Convert a ConcurrentList to a regular java.util.List for easy assertions. */
    private <E> List<E> toList(ConcurrentList<E> cl) {
        List<E> copy = new ArrayList<>(cl.size());
        for (E e : cl) {
            copy.add(e);
        }
        return copy;
    }

    /** Consume an {@link Iterator} into an array for comparison. */
    private <E> Object[] iteratorToArray(Iterator<E> it) {
        java.util.List<E> tmp = new java.util.ArrayList<>();
        while (it.hasNext()) {
            tmp.add(it.next());
        }
        return tmp.toArray();
    }
}

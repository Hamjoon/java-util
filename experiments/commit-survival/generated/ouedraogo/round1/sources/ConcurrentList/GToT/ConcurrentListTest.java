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
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentList}.
 *
 * The tests are grouped by the public API surface:
 * <ul>
 *   <li>Constructors &amp; immutable methods</li>
 *   <li>Mutable methods</li>
 *   <li>Unsupported operations</li>
 *   <li>Edge‑case &amp; exception handling</li>
 * </ul>
 *
 * No external mocking frameworks are required – the tests exercise the real
 * implementation using only the classes and methods present in the source file.
 */
public class ConcurrentListTest {

    /* --------------------------------------------------------------
     *  Helper methods
     * -------------------------------------------------------------- */
    private static <E> ConcurrentList<E> createList(E... elements) {
        List<E> backing = new ArrayList<>(Arrays.asList(elements));
        return new ConcurrentList<>(backing);
    }

    /* --------------------------------------------------------------
     *  1. Constructors & immutable APIs
     * -------------------------------------------------------------- */

    @Test
    public void testNoArgConstructorCreatesEmptyList() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        assertTrue(cl.isEmpty());
        assertEquals(0, cl.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNullThrowsException() {
        new ConcurrentList<String>(null);
    }

    @Test
    public void testEqualsAndHashCode() {
        ConcurrentList<Integer> cl1 = createList(1, 2, 3);
        ConcurrentList<Integer> cl2 = createList(1, 2, 3);
        List<Integer> plain = new ArrayList<>(Arrays.asList(1, 2, 3));

        // Equality with another ConcurrentList having same content
        assertTrue(cl1.equals(cl2));
        assertEquals(cl1.hashCode(), cl2.hashCode());

        // Equality with a plain List (delegated to underlying list)
        assertTrue(cl1.equals(plain));
        assertEquals(cl1.hashCode(), plain.hashCode());

        // Different content => not equal
        ConcurrentList<Integer> cl3 = createList(4, 5);
        assertFalse(cl1.equals(cl3));
    }

    @Test
    public void testToString() {
        ConcurrentList<String> cl = createList("a", "b", "c");
        assertEquals("[a, b, c]", cl.toString());
    }

    @Test
    public void testSizeAndIsEmpty() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        assertTrue(cl.isEmpty());
        assertEquals(0, cl.size());

        cl.add("x");
        assertFalse(cl.isEmpty());
        assertEquals(1, cl.size());
    }

    @Test
    public void testContainsAndContainsAll() {
        ConcurrentList<String> cl = createList("alpha", "beta", "gamma");
        assertTrue(cl.contains("beta"));
        assertFalse(cl.contains("delta"));

        // containsAll with a matching collection
        assertTrue(cl.containsAll(Arrays.asList("alpha", "gamma")));

        // containsAll with a non‑matching element
        assertFalse(cl.containsAll(Arrays.asList("alpha", "delta")));

        // containsAll with an empty collection should be true
        assertTrue(cl.containsAll(Collections.emptyList()));
    }

    @Test
    public void testGetIndexOfLastIndexOf() {
        ConcurrentList<String> cl = createList("x", "y", "x", "z");
        assertEquals("x", cl.get(0));
        assertEquals(0, cl.indexOf("x"));
        assertEquals(2, cl.lastIndexOf("x"));
        assertEquals(-1, cl.indexOf("nonexistent"));
    }

    @Test
    public void testIteratorProvidesSnapshot() {
        ConcurrentList<Integer> cl = createList(1, 2, 3);
        Iterator<Integer> it = cl.iterator();

        // Modify underlying list after iterator creation
        cl.add(4);
        cl.remove(Integer.valueOf(2));

        // Iterator should reflect the snapshot at creation time (1,2,3)
        List<Integer> snapshot = new ArrayList<>();
        while (it.hasNext()) {
            snapshot.add(it.next());
        }
        assertThat(snapshot, contains(1, 2, 3));
    }

    @Test
    public void testToArray() {
        ConcurrentList<String> cl = createList("a", "b");
        Object[] arr = cl.toArray();
        assertArrayEquals(new Object[]{"a", "b"}, arr);
    }

    @Test
    public void testToArrayWithTypedArray() {
        ConcurrentList<String> cl = createList("a", "b");
        String[] a = new String[0];
        String[] result = cl.toArray(a);
        assertArrayEquals(new String[]{"a", "b"}, result);
    }

    /* --------------------------------------------------------------
     *  2. Mutable APIs
     * -------------------------------------------------------------- */

    @Test
    public void testAddAndAddAll() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        assertTrue(cl.add("first"));
        assertEquals(1, cl.size());
        assertEquals("first", cl.get(0));

        // addAll with non‑empty collection
        List<String> more = Arrays.asList("second", "third");
        assertTrue(cl.addAll(more));
        assertEquals(3, cl.size());
        assertThat(cl, contains("first", "second", "third"));

        // addAll with empty collection should return false and not change size
        assertFalse(cl.addAll(Collections.emptyList()));
        assertEquals(3, cl.size());
    }

    @Test
    public void testAddAllAtIndex() {
        ConcurrentList<Integer> cl = createList(1, 4, 5);
        List<Integer> toInsert = Arrays.asList(2, 3);
        assertTrue(cl.addAll(1, toInsert));
        assertThat(cl, contains(1, 2, 3, 4, 5));
    }

    @Test
    public void testAddAtIndex() {
        ConcurrentList<String> cl = createList("a", "c");
        cl.add(1, "b");
        assertThat(cl, contains("a", "b", "c"));
    }

    @Test
    public void testSet() {
        ConcurrentList<String> cl = createList("old", "keep");
        String previous = cl.set(0, "new");
        assertEquals("old", previous);
        assertEquals("new", cl.get(0));
        assertEquals("keep", cl.get(1));
    }

    @Test
    public void testRemoveByIndexAndObject() {
        ConcurrentList<String> cl = createList("x", "y", "z");
        String removed = cl.remove(1);
        assertEquals("y", removed);
        assertThat(cl, contains("x", "z"));

        assertTrue(cl.remove("x"));
        assertFalse(cl.contains("x"));
        assertFalse(cl.remove("nonexistent"));
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        ConcurrentList<Integer> cl = createList(1, 2, 3, 4, 5);

        // removeAll – should remove 2 and 4
        assertTrue(cl.removeAll(Arrays.asList(2, 4)));
        assertThat(cl, contains(1, 3, 5));

        // retainAll – keep only 1 and 5
        assertTrue(cl.retainAll(Arrays.asList(1, 5, 99)));
        assertThat(cl, contains(1, 5));

        // Operations that make no change should return false
        assertFalse(cl.retainAll(Arrays.asList(1, 5)));
        assertFalse(cl.removeAll(Collections.emptyList()));
    }

    @Test
    public void testClear() {
        ConcurrentList<String> cl = createList("a", "b");
        cl.clear();
        assertTrue(cl.isEmpty());
        assertEquals(0, cl.size());
    }

    @Test
    public void testListIteratorProvidesSnapshot() {
        ConcurrentList<Integer> cl = createList(10, 20, 30);
        ListIterator<Integer> it = cl.listIterator();

        // Mutate the underlying list after iterator creation
        cl.add(40);
        cl.remove(Integer.valueOf(20));

        // Iterator should see the original snapshot (10,20,30)
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());
        assertEquals(Integer.valueOf(20), it.next());
        assertEquals(Integer.valueOf(30), it.next());
        assertFalse(it.hasNext());
    }

    /* --------------------------------------------------------------
     *  3. Unsupported operations
     * -------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorWithIndexThrows() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.listIterator(0);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSubListThrows() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.subList(0, 0);
    }

    /* --------------------------------------------------------------
     *  4. Edge‑case & exception handling
     * -------------------------------------------------------------- */

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWithNegativeIndex() {
        ConcurrentList<String> cl = createList("a");
        cl.get(-1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWithIndexEqualToSize() {
        ConcurrentList<String> cl = createList("a");
        cl.get(1); // size == 1, valid indices are 0
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetWithInvalidIndex() {
        ConcurrentList<String> cl = createList("a");
        cl.set(5, "b");
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testRemoveByIndexInvalid() {
        ConcurrentList<String> cl = createList("a");
        cl.remove(2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtInvalidIndex() {
        ConcurrentList<String> cl = createList("a");
        cl.add(5, "b");
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAllAtInvalidIndex() {
        ConcurrentList<String> cl = createList("a");
        cl.addAll(3, Arrays.asList("b"));
    }

    @Test
    public void testAddNullElement() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        assertTrue(cl.add(null));
        assertNull(cl.get(0));
        assertTrue(cl.contains(null));
    }

    @Test
    public void testContainsNullWhenAbsent() {
        ConcurrentList<String> cl = createList("x", "y");
        assertFalse(cl.contains(null));
    }

    @Test
    public void testIteratorDoesNotSupportRemove() {
        ConcurrentList<Integer> cl = createList(1, 2, 3);
        Iterator<Integer> it = cl.iterator();
        assertTrue(it.hasNext());
        it.next();
        try {
            it.remove();
            fail("Iterator.remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Expected – the underlying iterator is from a snapshot ArrayList, but we enforce read‑only semantics
        }
    }
}

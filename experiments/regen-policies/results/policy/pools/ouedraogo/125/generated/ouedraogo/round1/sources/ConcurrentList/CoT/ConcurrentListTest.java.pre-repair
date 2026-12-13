package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import org.junit.Before;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentListTest {

    private ConcurrentList<String> list;

    @Before
    public void setUp() {
        list = new ConcurrentList<>();
    }

    /* --------------------------------------------------------------------- *
     *  Public constructors
     * --------------------------------------------------------------------- */

    @Test
    public void testNoArgConstructorCreatesEmptyList() {
        ConcurrentList<Integer> empty = new ConcurrentList<>();
        assertTrue(empty.isEmpty());
        assertEquals(0, empty.size());
    }

    @Test
    public void testCapacityConstructorCreatesEmptyList() {
        ConcurrentList<Integer> withCap = new ConcurrentList<>(10);
        assertTrue(withCap.isEmpty());
        assertEquals(0, withCap.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWrappingConstructorRejectsNull() {
        new ConcurrentList<String>(null);
    }

    @Test
    public void testWrappingConstructorUsesProvidedList() {
        List<String> backing = new ArrayList<>();
        backing.add("a");
        ConcurrentList<String> wrapped = new ConcurrentList<>(backing);
        assertEquals(1, wrapped.size());
        assertEquals("a", wrapped.get(0));
        // modify backing list directly and see change reflected
        backing.add("b");
        assertEquals(2, wrapped.size());
        assertEquals("b", wrapped.get(1));
    }

    /* --------------------------------------------------------------------- *
     *  Immutable API tests
     * --------------------------------------------------------------------- */

    @Test
    public void testAddAndSize() {
        assertTrue(list.add("one"));
        assertTrue(list.add("two"));
        assertEquals(2, list.size());
    }

    @Test
    public void testIsEmptyAndClear() {
        assertTrue(list.isEmpty());
        list.add("x");
        assertFalse(list.isEmpty());
        list.clear();
        assertTrue(list.isEmpty());
    }

    @Test
    public void testContainsAndContainsAll() {
        list.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(list.contains("b"));
        assertFalse(list.contains("z"));
        Collection<String> sub = Arrays.asList("a", "c");
        assertTrue(list.containsAll(sub));
        Collection<String> sup = Arrays.asList("a", "c", "z");
        assertFalse(list.containsAll(sup));
    }

    @Test
    public void testGetIndexOfLastIndexOf() {
        list.addAll(Arrays.asList("x", "y", "x", "z"));
        assertEquals("x", list.get(0));
        assertEquals(0, list.indexOf("x"));
        assertEquals(2, list.lastIndexOf("x"));
        assertEquals(-1, list.indexOf("not-present"));
    }

    @Test
    public void testIteratorSnapshotBehaviour() {
        list.addAll(Arrays.asList("a", "b"));
        Iterator<String> it = list.iterator();
        // modify list after iterator creation
        list.add("c");
        // iterator should not see the new element
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testListIteratorSnapshotBehaviour() {
        list.addAll(Arrays.asList("1", "2"));
        ListIterator<String> lit = list.listIterator();
        list.add("3"); // modify after obtaining iterator
        assertTrue(lit.hasNext());
        assertEquals("1", lit.next());
        assertEquals("2", lit.next());
        assertFalse(lit.hasNext());
    }

    @Test
    public void testToArray() {
        list.addAll(Arrays.asList("alpha", "beta"));
        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{"alpha", "beta"}, arr);

        String[] strArr = list.toArray(new String[0]);
        assertArrayEquals(new String[]{"alpha", "beta"}, strArr);
    }

    @Test
    public void testEqualsHashCodeToString() {
        ConcurrentList<String> other = new ConcurrentList<>();
        list.addAll(Arrays.asList("x", "y"));
        other.addAll(Arrays.asList("x", "y"));
        assertTrue(list.equals(other));
        assertEquals(list.hashCode(), other.hashCode());
        assertEquals("[x, y]", list.toString());
    }

    /* --------------------------------------------------------------------- *
     *  Mutable API basic tests
     * --------------------------------------------------------------------- */

    @Test
    public void testAddAll() {
        Collection<String> coll = Arrays.asList("p", "q");
        assertTrue(list.addAll(coll));
        assertEquals(2, list.size());
    }

    @Test
    public void testAddAllWithIndex() {
        list.addAll(Arrays.asList("a", "b", "c"));
        Collection<String> extra = Arrays.asList("x", "y");
        assertTrue(list.addAll(1, extra));
        assertEquals(Arrays.asList("a", "x", "y", "b", "c"), list);
    }

    @Test
    public void testAddAtIndex() {
        list.addAll(Arrays.asList("first", "second"));
        list.add(1, "inserted");
        assertEquals(Arrays.asList("first", "inserted", "second"), list);
    }

    @Test
    public void testSet() {
        list.addAll(Arrays.asList("old"));
        String prev = list.set(0, "new");
        assertEquals("old", prev);
        assertEquals("new", list.get(0));
    }

    @Test
    public void testRemoveByIndex() {
        list.addAll(Arrays.asList("a", "b", "c"));
        String removed = list.remove(1);
        assertEquals("b", removed);
        assertEquals(Arrays.asList("a", "c"), list);
    }

    @Test
    public void testRemoveObject() {
        list.addAll(Arrays.asList("a", "b", "a"));
        assertTrue(list.remove("a"));
        assertEquals(Arrays.asList("b", "a"), list);
        assertFalse(list.remove("z"));
    }

    @Test
    public void testRemoveAll() {
        list.addAll(Arrays.asList("a", "b", "c", "b"));
        assertTrue(list.removeAll(Arrays.asList("b", "c")));
        assertEquals(Arrays.asList("a"), list);
    }

    @Test
    public void testRetainAll() {
        list.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(list.retainAll(Arrays.asList("a", "c")));
        assertEquals(Arrays.asList("a", "c"), list);
    }

    @Test
    public void testClear() {
        list.addAll(Arrays.asList("x", "y"));
        list.clear();
        assertTrue(list.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  Edge case & exception tests
     * --------------------------------------------------------------------- */

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetOutOfBounds() {
        list.add("only");
        list.get(5);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtInvalidIndex() {
        list.add(2, "oops");
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetOutOfBounds() {
        list.set(0, "nope");
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testRemoveIndexOutOfBounds() {
        list.remove(0);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorWithIndexUnsupported() {
        list.listIterator(0);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSubListUnsupported() {
        list.subList(0, 1);
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllNullCollection() {
        list.addAll((Collection<String>) null);
    }

    @Test
    public void testIteratorDoesNotReflectConcurrentModification() {
        list.addAll(Arrays.asList("a", "b"));
        Iterator<String> it = list.iterator();
        // modify the list while iterator is held
        list.add("c");
        // iterator should still iterate over the snapshot (a, b)
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testContainsNullWhenBackingListAllowsNull() {
        list.add(null);
        assertTrue(list.contains(null));
        assertEquals(1, list.size());
    }

    @Test
    public void testEqualsWithDifferentType() {
        assertFalse(list.equals("not a list"));
    }

    @Test
    public void testHashCodeConsistency() {
        int h1 = list.hashCode();
        int h2 = list.hashCode();
        assertEquals(h1, h2);
    }

    @Test
    public void testToStringEmpty() {
        assertEquals("[]", list.toString());
    }
}

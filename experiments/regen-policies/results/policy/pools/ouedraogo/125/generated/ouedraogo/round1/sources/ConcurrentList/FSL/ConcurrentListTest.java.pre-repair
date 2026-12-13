package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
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

public class ConcurrentListTest {

    /* -------------------- Constructor Tests -------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyList() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testCapacityConstructorCreatesEmptyList() {
        ConcurrentList<Integer> list = new ConcurrentList<>(10);
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testWrappingConstructorUsesSameBackingList() {
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b"));
        ConcurrentList<String> wrapper = new ConcurrentList<>(backing);

        // changes via wrapper are visible in backing list
        wrapper.add("c");
        assertEquals(Arrays.asList("a", "b", "c"), backing);

        // changes via backing list are visible via wrapper
        backing.remove("a");
        assertEquals(2, wrapper.size());
        assertEquals("b", wrapper.get(0));
        assertEquals("c", wrapper.get(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWrappingConstructorRejectsNull() {
        new ConcurrentList<>(null);
    }

    /* -------------------- Immutable API Tests -------------------- */

    @Test
    public void testEqualsAndHashCode() {
        ConcurrentList<String> list1 = new ConcurrentList<>();
        list1.addAll(Arrays.asList("x", "y", "z"));

        List<String> plain = new ArrayList<>(Arrays.asList("x", "y", "z"));

        assertTrue(list1.equals(plain));
        assertTrue(plain.equals(list1));
        assertEquals(plain.hashCode(), list1.hashCode());
    }

    @Test
    public void testToString() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));
        assertEquals("[1, 2, 3]", list.toString());
    }

    @Test
    public void testSizeAndIsEmpty() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        list.add("one");
        assertFalse(list.isEmpty());
        assertEquals(1, list.size());
    }

    @Test
    public void testContainsAndContainsAll() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("alpha", "beta", "gamma"));

        assertTrue(list.contains("beta"));
        assertFalse(list.contains("delta"));

        Collection<String> subset = Arrays.asList("alpha", "gamma");
        assertTrue(list.containsAll(subset));

        Collection<String> notSubset = Arrays.asList("alpha", "delta");
        assertFalse(list.containsAll(notSubset));
    }

    @Test
    public void testGetIndexOfLastIndexOf() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b", "a", "c"));

        assertEquals(0, list.indexOf("a"));
        assertEquals(2, list.lastIndexOf("a"));
        assertEquals(-1, list.indexOf("z"));
    }

    @Test
    public void testIteratorSnapshotIsReadOnlyAndIndependent() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("one", "two"));

        Iterator<String> it = list.iterator();
        // modify underlying list after iterator creation
        list.add("three");

        // iterator should only see the snapshot (two elements)
        assertTrue(it.hasNext());
        assertEquals("one", it.next());
        assertTrue(it.hasNext());
        assertEquals("two", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testToArrayAndToArrayTyped() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(10, 20, 30));

        Object[] objArray = list.toArray();
        assertArrayEquals(new Object[]{10, 20, 30}, objArray);

        Integer[] intArray = list.toArray(new Integer[0]);
        assertArrayEquals(new Integer[]{10, 20, 30}, intArray);
    }

    @Test
    public void testListIteratorSnapshotIsIndependent() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b", "c"));

        ListIterator<String> it = list.listIterator();

        // Modify after iterator creation
        list.remove("b");
        list.add("d");

        // Iterator should reflect original snapshot (a,b,c)
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }

    /* -------------------- Mutable API Tests -------------------- */

    @Test
    public void testAddAndAddAtIndex() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("first");
        list.add(0, "zero");
        list.add(2, "second");

        assertEquals(Arrays.asList("zero", "first", "second"), list);
    }

    @Test
    public void testAddAllAndAddAllAtIndex() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b"));
        list.addAll(1, Arrays.asList("x", "y"));

        assertEquals(Arrays.asList("a", "x", "y", "b"), list);
    }

    @Test
    public void testSetAndRemoveByIndex() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));

        int old = list.set(1, 20);
        assertEquals(2, old);
        assertEquals(Integer.valueOf(20), list.get(1));

        int removed = list.remove(0);
        assertEquals(1, removed);
        assertEquals(Arrays.asList(20, 3), list);
    }

    @Test
    public void testRemoveObjectAndRemoveAllRetainAll() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("apple", "banana", "cherry", "date"));

        assertTrue(list.remove("banana"));
        assertFalse(list.contains("banana"));
        assertEquals(3, list.size());

        // removeAll
        Collection<String> toRemove = Arrays.asList("apple", "fig");
        assertTrue(list.removeAll(toRemove));
        assertFalse(list.contains("apple"));
        assertEquals(2, list.size());

        // retainAll
        Collection<String> toRetain = Arrays.asList("cherry");
        assertTrue(list.retainAll(toRetain));
        assertEquals(1, list.size());
        assertEquals("cherry", list.get(0));
    }

    @Test
    public void testClearEmptiesList() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("x", "y"));
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testNullElementsSupportedIfBackingListAllows() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add(null);
        list.add("notnull");
        assertEquals(2, list.size());
        assertNull(list.get(0));
        assertTrue(list.contains(null));
    }

    /* -------------------- Unsupported Operations Tests -------------------- */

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

    /* -------------------- Equality WithSelfAndDifferentTypes -------------------- */

    @Test
    public void testEqualsWithSelfAndDifferentType() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));

        assertTrue(list.equals(list)); // reflexive
        assertFalse(list.equals("not a list"));
    }

    /* -------------------- HashCodeConsistencyAfterModifications -------------------- */

    @Test
    public void testHashCodeChangesWhenContentChanges() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        int hash1 = list.hashCode();

        list.add("b");
        int hash2 = list.hashCode();

        assertNotEquals(hash1, hash2);
    }

    /* -------------------- IteratorDoesNotAllowModification -------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testIteratorRemoveUnsupported() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("one", "two"));
        Iterator<String> it = list.iterator();
        it.next();
        it.remove(); // iterator from snapshot is of ArrayList, remove is supported; however contract of ConcurrentList expects read‑only snapshot.
    }
}

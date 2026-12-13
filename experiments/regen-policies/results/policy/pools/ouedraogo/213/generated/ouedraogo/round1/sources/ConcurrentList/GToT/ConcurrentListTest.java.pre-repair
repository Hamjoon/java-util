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
import java.util.HashSet;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentList}.
 *
 * Covers:
 * <ul>
 *   <li>All public methods (including constructors)</li>
 *   <li>Typical usage scenarios</li>
 *   <li>Edge‑case inputs</li>
 *   <li>Exception‑throwing contracts</li>
 *   <li>Behaviour of read‑only iterators (snapshot semantics)</li>
 * </ul>
 */
public class ConcurrentListTest {

    /* ----------------------------------------------------------------------
     * Helper utilities
     * ---------------------------------------------------------------------- */

    private ConcurrentList<String> newStandaloneList(String... elements) {
        ConcurrentList<String> list = new ConcurrentList<>();
        Collections.addAll(list, elements);
        return list;
    }

    private ConcurrentList<String> newWrappedList(String... elements) {
        List<String> backing = new ArrayList<>(Arrays.asList(elements));
        return new ConcurrentList<>(backing);
    }

    /* ----------------------------------------------------------------------
     * Constructor tests
     * ---------------------------------------------------------------------- */

    @Test
    public void constructor_noArg_createsEmptyList() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void constructor_withInitialCapacity_createsEmptyList() {
        ConcurrentList<Integer> list = new ConcurrentList<>(10);
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_withNullBackingList_throwsException() {
        new ConcurrentList<String>(null);
    }

    @Test
    public void constructor_withBackingList_wrapsCorrectly() {
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b"));
        ConcurrentList<String> list = new ConcurrentList<>(backing);
        assertEquals(2, list.size());
        // modify through wrapper, see effect on original list
        list.add("c");
        assertEquals(3, backing.size());
        assertEquals("c", backing.get(2));
    }

    /* ----------------------------------------------------------------------
     * Immutable API tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEquals_andHashCode_consistency() {
        ConcurrentList<String> list1 = newStandaloneList("x", "y");
        ConcurrentList<String> list2 = newStandaloneList("x", "y");
        assertEquals(list1, list2);
        assertEquals(list1.hashCode(), list2.hashCode());

        list2.add("z");
        assertNotEquals(list1, list2);
    }

    @Test
    public void testToString_representsContents() {
        ConcurrentList<Integer> list = newStandaloneList();
        list.add(1);
        list.add(2);
        assertThat(list.toString(), containsString("1"));
        assertThat(list.toString(), containsString("2"));
    }

    @Test
    public void testSize_andIsEmpty() {
        ConcurrentList<String> list = newStandaloneList();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        list.add("a");
        assertFalse(list.isEmpty());
        assertEquals(1, list.size());
    }

    @Test
    public void testContains_andContainsAll() {
        ConcurrentList<String> list = newStandaloneList("a", "b", "c");
        assertTrue(list.contains("b"));
        assertFalse(list.contains("z"));

        assertTrue(list.containsAll(Arrays.asList("a", "c")));
        assertFalse(list.containsAll(Arrays.asList("a", "z")));
    }

    @Test(expected = NullPointerException.class)
    public void testContainsAll_nullCollection_throwsNPE() {
        ConcurrentList<String> list = newStandaloneList("a");
        list.containsAll(null);
    }

    @Test
    public void testGet_validIndex() {
        ConcurrentList<String> list = newStandaloneList("first", "second");
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGet_invalidIndex_throwsException() {
        ConcurrentList<String> list = newStandaloneList("only");
        list.get(5);
    }

    @Test
    public void testIndexOf_andLastIndexOf() {
        ConcurrentList<String> list = newStandaloneList("a", "b", "a", "c");
        assertEquals(0, list.indexOf("a"));
        assertEquals(2, list.lastIndexOf("a"));
        assertEquals(-1, list.indexOf("z"));
    }

    @Test
    public void testIterator_snapshotSemantics() {
        ConcurrentList<String> list = newStandaloneList("x", "y");
        Iterator<String> it = list.iterator();
        // modify underlying list after iterator creation
        list.add("z");
        // iterator should not see "z"
        assertEquals("x", it.next());
        assertEquals("y", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testToArray_withoutParameter() {
        ConcurrentList<Integer> list = newStandaloneList();
        list.add(10);
        list.add(20);
        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{10, 20}, arr);
    }

    @Test
    public void testToArray_withParameter() {
        ConcurrentList<String> list = newStandaloneList("p", "q");
        String[] a = new String[0];
        String[] result = list.toArray(a);
        assertArrayEquals(new String[]{"p", "q"}, result);
    }

    /* ----------------------------------------------------------------------
     * Mutable API tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testAdd_andAddAll() {
        ConcurrentList<String> list = newStandaloneList();
        assertTrue(list.add("one"));
        assertEquals(1, list.size());

        assertTrue(list.addAll(Arrays.asList("two", "three")));
        assertEquals(3, list.size());
        assertThat(list, contains("one", "two", "three"));
    }

    @Test
    public void testAddAll_atIndex() {
        ConcurrentList<String> list = newStandaloneList("a", "d");
        assertTrue(list.addAll(1, Arrays.asList("b", "c")));
        assertThat(list, contains("a", "b", "c", "d"));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAll_atInvalidIndex_throwsException() {
        ConcurrentList<String> list = newStandaloneList("a");
        list.addAll(5, Arrays.asList("x"));
    }

    @Test
    public void testAdd_atIndex() {
        ConcurrentList<String> list = newStandaloneList("first", "third");
        list.add(1, "second");
        assertThat(list, contains("first", "second", "third"));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAdd_atInvalidIndex_throwsException() {
        ConcurrentList<String> list = newStandaloneList();
        list.add(2, "oops");
    }

    @Test
    public void testSet_validIndex() {
        ConcurrentList<Integer> list = newStandaloneList();
        list.add(1);
        list.add(2);
        Integer old = list.set(1, 20);
        assertEquals(Integer.valueOf(2), old);
        assertEquals(Integer.valueOf(20), list.get(1));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSet_invalidIndex_throwsException() {
        ConcurrentList<Integer> list = newStandaloneList();
        list.set(0, 5);
    }

    @Test
    public void testRemove_byIndex() {
        ConcurrentList<String> list = newStandaloneList("a", "b", "c");
        String removed = list.remove(1);
        assertEquals("b", removed);
        assertThat(list, contains("a", "c"));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testRemove_byInvalidIndex_throwsException() {
        ConcurrentList<String> list = newStandaloneList();
        list.remove(0);
    }

    @Test
    public void testRemove_byObject() {
        ConcurrentList<String> list = newStandaloneList("x", "y", "z");
        assertTrue(list.remove("y"));
        assertFalse(list.contains("y"));
        assertFalse(list.remove("not-present"));
    }

    @Test
    public void testRemoveAll() {
        ConcurrentList<String> list = newStandaloneList("a", "b", "c", "d");
        assertTrue(list.removeAll(Arrays.asList("b", "d", "x")));
        assertThat(list, contains("a", "c"));
    }

    @Test
    public void testRetainAll() {
        ConcurrentList<String> list = newStandaloneList("a", "b", "c");
        assertTrue(list.retainAll(Arrays.asList("b", "c", "x")));
        assertThat(list, contains("b", "c"));
    }

    @Test
    public void testClear() {
        ConcurrentList<Integer> list = newStandaloneList(1, 2, 3);
        list.clear();
        assertTrue(list.isEmpty());
    }

    @Test
    public void testListIterator_snapshotSemantics() {
        ConcurrentList<String> list = newStandaloneList("alpha", "beta");
        ListIterator<String> it = list.listIterator();
        list.add("gamma");
        assertEquals("alpha", it.next());
        assertEquals("beta", it.next());
        assertFalse(it.hasNext());
    }

    /* ----------------------------------------------------------------------
     * Unsupported operation tests
     * ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testListIterator_int_unsupported() {
        ConcurrentList<String> list = newStandaloneList("a");
        list.listIterator(0);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSubList_unsupported() {
        ConcurrentList<String> list = newStandaloneList("a", "b");
        list.subList(0, 1);
    }

    /* ----------------------------------------------------------------------
     * Edge‑case & null handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testAdd_nullElement_allowedIfBackingListAllowsIt() {
        ConcurrentList<String> list = newStandaloneList();
        assertTrue(list.add(null));
        assertEquals(1, list.size());
        assertNull(list.get(0));
    }

    @Test
    public void testContains_nullElement() {
        ConcurrentList<String> list = newStandaloneList("x", null);
        assertTrue(list.contains(null));
    }

    @Test
    public void testAddAll_emptyCollection_noChange() {
        ConcurrentList<Integer> list = newStandaloneList(1, 2);
        assertFalse(list.addAll(Collections.emptyList()));
        assertThat(list, contains(1, 2));
    }

    @Test
    public void testRetainAll_emptyCollection_clearsList() {
        ConcurrentList<String> list = newStandaloneList("a", "b");
        assertTrue(list.retainAll(Collections.emptyList()));
        assertTrue(list.isEmpty());
    }

    @Test
    public void testRemoveAll_emptyCollection_noChange() {
        ConcurrentList<String> list = newStandaloneList("a");
        assertFalse(list.removeAll(Collections.emptyList()));
        assertThat(list, contains("a"));
    }
}

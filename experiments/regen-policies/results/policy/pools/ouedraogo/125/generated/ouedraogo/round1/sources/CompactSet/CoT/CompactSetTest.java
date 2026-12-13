package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class CompactSetTest {

    /** --------------------------------------------------------------------
     *  List of public methods (including static builder) extracted from CompactSet
     *  --------------------------------------------------------------------
     *  int size()
     *  boolean isEmpty()
     *  boolean contains(Object o)
     *  boolean add(E e)
     *  boolean remove(Object o)
     *  void clear()
     *  boolean containsAll(Collection<?> c)
     *  boolean addAll(Collection<? extends E> c)
     *  boolean retainAll(Collection<?> c)
     *  boolean removeAll(Collection<?> c)
     *  Iterator<E> iterator()
     *  Object[] toArray()
     *  <T> T[] toArray(T[] a)
     *  boolean equals(Object o)
     *  int hashCode()
     *  String toString()
     *  static <E> CompactSet.Builder<E> builder()
     * --------------------------------------------------------------------- */

    /* --------------------------------------------------------------------
     *  Basic functionality tests for the default (case‑sensitive, unordered) set
     * -------------------------------------------------------------------- */
    @Test
    public void testEmptySetBasics() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains("anything"));
        assertArrayEquals(new Object[0], set.toArray());

        // clear on empty set should stay empty and not throw
        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddAndContains() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("one"));
        assertTrue(set.contains("one"));
        assertEquals(1, set.size());

        // adding duplicate returns false and size unchanged
        assertFalse(set.add("one"));
        assertEquals(1, set.size());

        // null handling – CompactMap permits null keys, so we expect it to work
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(2, set.size());
    }

    @Test
    public void testRemove() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        assertTrue(set.remove("a"));
        assertFalse(set.contains("a"));
        assertEquals(1, set.size());

        // removing non‑existing element returns false
        assertFalse(set.remove("c"));
        assertEquals(1, set.size());

        // remove null (if previously added)
        set.add(null);
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
    }

    @Test
    public void testAddAllAndContainsAll() {
        CompactSet<Integer> set = new CompactSet<>();
        List<Integer> list = Arrays.asList(1, 2, 3, 2, 1);
        assertTrue(set.addAll(list));               // modified
        assertEquals(3, set.size());                // duplicates ignored
        assertTrue(set.containsAll(Arrays.asList(1, 2, 3)));
        assertFalse(set.containsAll(Arrays.asList(4)));

        // adding an empty collection returns false
        assertFalse(set.addAll(Collections.emptyList()));
    }

    @Test
    public void testRetainAllAndRemoveAll() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("a", "b", "c", "d"));

        // retain only a subset
        assertTrue(set.retainAll(Arrays.asList("b", "c", "x")));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("b", "c")));

        // removeAll with elements not present should return false
        assertFalse(set.removeAll(Arrays.asList("y", "z")));

        // removeAll existing elements
        assertTrue(set.removeAll(Arrays.asList("b")));
        assertFalse(set.contains("b"));
        assertEquals(1, set.size());
    }

    @Test
    public void testIteratorAndToArray() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("first", "second", "third"));

        // iterator should traverse all elements (order undefined for default)
        Set<String> iterated = new HashSet<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertEquals(new HashSet<>(Arrays.asList("first", "second", "third")), iterated);

        // toArray without type
        Object[] arr = set.toArray();
        assertThat(arr, arrayWithSize(3));
        assertThat(Arrays.asList(arr), containsInAnyOrder("first", "second", "third"));

        // toArray with typed array
        String[] typed = set.toArray(new String[0]);
        assertThat(Arrays.asList(typed), containsInAnyOrder("first", "second", "third"));
    }

    @Test
    public void testEqualsHashCodeToString() {
        CompactSet<Integer> set1 = new CompactSet<>();
        CompactSet<Integer> set2 = new CompactSet<>();

        set1.addAll(Arrays.asList(5, 10, 15));
        set2.addAll(Arrays.asList(15, 5, 10));

        assertEquals(set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());
        assertEquals("[5, 10, 15]", set1.toString().replaceAll("\\s", "")); // order may vary but content matches
    }

    /* --------------------------------------------------------------------
     *  Builder configuration tests – ordering and case sensitivity
     * -------------------------------------------------------------------- */
    @Test
    public void testInsertionOrderBuilder() {
        CompactSet<String> set = CompactSet.<String>builder()
                .insertionOrder()
                .build();

        set.addAll(Arrays.asList("first", "second", "third"));
        Iterator<String> it = set.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
    }

    @Test
    public void testSortedOrderBuilder() {
        CompactSet<Integer> set = CompactSet.<Integer>builder()
                .sortedOrder()
                .build();

        set.addAll(Arrays.asList(30, 10, 20));
        Iterator<Integer> it = set.iterator();
        assertEquals(Integer.valueOf(10), it.next());
        assertEquals(Integer.valueOf(20), it.next());
        assertEquals(Integer.valueOf(30), it.next());
    }

    @Test
    public void testReverseOrderBuilder() {
        CompactSet<Integer> set = CompactSet.<Integer>builder()
                .reverseOrder()
                .build();

        set.addAll(Arrays.asList(1, 3, 2));
        Iterator<Integer> it = set.iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
    }

    @Test
    public void testNoOrderBuilder() {
        CompactSet<String> set = CompactSet.<String>builder()
                .noOrder()
                .build();

        set.addAll(Arrays.asList("x", "y", "z"));
        // order is unspecified, just verify all elements are present
        assertThat(set, containsInAnyOrder("x", "y", "z"));
    }

    @Test
    public void testCaseInsensitiveBuilder() {
        CompactSet<String> set = CompactSet.<String>builder()
                .caseSensitive(false)   // case‑insensitive
                .build();

        assertTrue(set.add("Hello"));
        // duplicate in different case should not be added
        assertFalse(set.add("hello"));
        assertEquals(1, set.size());
        assertTrue(set.contains("HELLO"));
    }

    /* --------------------------------------------------------------------
     *  Edge‑case / exception tests
     * -------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNullCollectionThrowsNPE() {
        // CompactSet(Collection) should NPE when collection is null
        new CompactSet<String>((Collection<String>) null);
    }

    @Test
    public void testBuilderRejectsCompactSizeLessThanTwo() {
        try {
            CompactSet.<String>builder()
                    .compactSize(1)        // illegal size
                    .build();
            fail("Expected IllegalStateException due to compactSize < 2");
        } catch (IllegalStateException ex) {
            assertThat(ex.getMessage(), containsString("compactSize() must be >= 2"));
        }
    }

    @Test
    public void testAddAllWithNullElements() {
        CompactSet<String> set = new CompactSet<>();
        List<String> list = new ArrayList<>();
        list.add(null);
        list.add("a");
        list.add(null); // duplicate null

        assertTrue(set.addAll(list));
        assertEquals(2, set.size()); // null + "a"
        assertTrue(set.contains(null));
        assertTrue(set.contains("a"));
    }

    @Test
    public void testRetainAllWithEmptyCollectionEmptiesSet() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertTrue(set.retainAll(Collections.emptyList()));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRemoveAllWithNullCollectionThrowsNPE() {
        CompactSet<String> set = new CompactSet<>();
        set.add("x");
        try {
            set.removeAll(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // Expected behaviour – Map.keySet().removeAll forwards NPE
        }
    }

    @Test
    public void testToArrayWithTooSmallSuppliedArray() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        String[] supplied = new String[2]; // smaller than set size
        String[] result = set.toArray(supplied);
        // result should be a new array of correct size, not the supplied one
        assertNotSame(supplied, result);
        assertArrayEquals(new String[]{"a", "b", "c"}, result);
    }

    @Test
    public void testToArrayWithExactSizeSuppliedArray() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("x", "y"));
        String[] supplied = new String[2];
        String[] result = set.toArray(supplied);
        // result may be the supplied array itself
        assertSame(supplied, result);
        assertArrayEquals(new String[]{"x", "y"}, result);
    }
}

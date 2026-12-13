package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactSetTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    private CompactSet<String> createSet(String... elements) {
        CompactSet<String> set = CompactSet.<String>builder().build();
        Collections.addAll(set, elements);
        return set;
    }

    /* --------------------------------------------------------------------- */
    /* Basic public API method tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSizeAndIsEmpty() {
        CompactSet<Integer> empty = CompactSet.<Integer>builder().build();
        assertTrue(empty.isEmpty());
        assertEquals(0, empty.size());

        empty.add(1);
        assertFalse(empty.isEmpty());
        assertEquals(1, empty.size());
    }

    @Test
    public void testAddAndContains() {
        CompactSet<String> set = CompactSet.<String>builder().build();
        assertTrue(set.add("foo"));
        assertTrue(set.contains("foo"));
        // duplicate add should return false and not change size
        assertFalse(set.add("foo"));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemove() {
        CompactSet<Integer> set = createSet("1", "2", "3");
        assertTrue(set.remove(2));
        assertFalse(set.contains(2));
        assertEquals(2, set.size());

        // removing non‑existent element returns false
        assertFalse(set.remove(99));
    }

    @Test
    public void testClear() {
        CompactSet<String> set = createSet("a", "b", "c");
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testContainsAll() {
        CompactSet<String> set = createSet("x", "y", "z");
        Collection<String> col = Arrays.asList("x", "y");
        assertTrue(set.containsAll(col));

        col = Arrays.asList("x", "missing");
        assertFalse(set.containsAll(col));
    }

    @Test
    public void testAddAll() {
        CompactSet<String> set = CompactSet.<String>builder().build();
        Collection<String> col = Arrays.asList("a", "b", "a");
        assertTrue(set.addAll(col));
        assertEquals(2, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
    }

    @Test
    public void testRetainAll() {
        CompactSet<Integer> set = createSet("1", "2", "3");
        Collection<Integer> keep = Arrays.asList(2, 3, 4);
        assertTrue(set.retainAll(keep));
        assertEquals(2, set.size());
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));
        assertFalse(set.contains(1));
    }

    @Test
    public void testRemoveAll() {
        CompactSet<String> set = createSet("a", "b", "c");
        Collection<String> remove = Arrays.asList("b", "d");
        assertTrue(set.removeAll(remove));
        assertEquals(2, set.size());
        assertFalse(set.contains("b"));
        assertTrue(set.contains("a"));
        assertTrue(set.contains("c"));
    }

    @Test
    public void testIteratorOrderInsertion() {
        CompactSet<String> set = CompactSet.<String>builder()
                .insertionOrder()
                .build();
        set.add("first");
        set.add("second");
        set.add("third");

        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertThat(iterated, contains("first", "second", "third"));
    }

    @Test
    public void testIteratorOrderSorted() {
        CompactSet<String> set = CompactSet.<String>builder()
                .sortedOrder()
                .build();
        set.add("b");
        set.add("c");
        set.add("a");

        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertThat(iterated, contains("a", "b", "c"));
    }

    @Test
    public void testIteratorOrderReverse() {
        CompactSet<String> set = CompactSet.<String>builder()
                .reverseOrder()
                .build();
        set.add("a");
        set.add("b");
        set.add("c");

        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertThat(iterated, contains("c", "b", "a"));
    }

    @Test
    public void testToArray() {
        CompactSet<Integer> set = createSet("5", "1", "3");
        Object[] array = set.toArray();
        // order should match iterator order for the chosen configuration (default unordered)
        assertEquals(set.size(), array.length);
        Set<Object> arraySet = new HashSet<>(Arrays.asList(array));
        assertThat(arraySet, containsInAnyOrder(5, 1, 3));
    }

    @Test
    public void testToArrayWithTypedArray() {
        CompactSet<String> set = createSet("x", "y");
        String[] a = new String[0];
        String[] result = set.toArray(a);
        assertEquals(2, result.length);
        assertThat(Arrays.asList(result), containsInAnyOrder("x", "y"));
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactSet<String> set1 = createSet("a", "b");
        CompactSet<String> set2 = createSet("b", "a");
        HashSet<String> hashSet = new HashSet<>(Arrays.asList("a", "b"));

        assertTrue(set1.equals(set2));
        assertTrue(set2.equals(set1));
        assertTrue(set1.equals(hashSet));
        assertEquals(set1.hashCode(), set2.hashCode());
        assertEquals(set1.hashCode(), hashSet.hashCode());
    }

    @Test
    public void testToString() {
        CompactSet<Integer> set = createSet("10", "20");
        String s = set.toString();
        // The string representation should contain the elements (order not guaranteed)
        assertThat(s, allOf(containsString("10"), containsString("20")));
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case and exception handling tests                               */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollection() {
        new CompactSet<String>((Collection<String>) null);
    }

    @Test(expected = IllegalStateException.class)
    public void testBuilderWithInvalidCompactSize() {
        // CompactSize < 2 should trigger IllegalStateException in CompactSet ctor
        CompactSet.<String>builder()
                .compactSize(1)
                .build();
    }

    @Test
    public void testCaseInsensitiveBehavior() {
        CompactSet<String> set = CompactSet.<String>builder()
                .caseSensitive(false)   // makes map case‑insensitive
                .build();
        assertTrue(set.add("Hello"));
        // Adding a case‑variant should not increase size and should return false
        assertFalse(set.add("hello"));
        assertEquals(1, set.size());
        assertTrue(set.contains("HELLO"));
    }

    @Test
    public void testAddNullElement() {
        CompactSet<String> set = CompactSet.<String>builder().build();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // Adding null again should return false
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testIteratorRemove() {
        CompactSet<Integer> set = createSet("1", "2", "3");
        Iterator<Integer> it = set.iterator();
        while (it.hasNext()) {
            Integer val = it.next();
            if (val == 2) {
                it.remove();
            }
        }
        assertFalse(set.contains(2));
        assertEquals(2, set.size());
    }

    @Test
    public void testAddAllWithNullCollection() {
        CompactSet<String> set = CompactSet.<String>builder().build();
        try {
            set.addAll(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // Expected
        }
    }

    @Test
    public void testContainsAllWithNullElementInCollection() {
        CompactSet<String> set = CompactSet.<String>builder().build();
        set.add(null);
        List<String> col = Arrays.asList(null, "x");
        assertFalse(set.containsAll(col));
    }

    @Test
    public void testRetainAllWithEmptyCollection() {
        CompactSet<String> set = createSet("a", "b");
        assertTrue(set.retainAll(Collections.emptyList()));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRemoveAllWithEmptyCollection() {
        CompactSet<String> set = createSet("a", "b");
        assertFalse(set.removeAll(Collections.emptyList()));
        assertEquals(2, set.size());
    }
}

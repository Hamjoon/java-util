package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSetTest {

    /* -------------------------------------------------------------
     *  Constructor tests
     * ------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testCollectionConstructorCopiesElements() {
        List<String> list = Arrays.asList("a", "b", "c");
        CompactSet<String> set = new CompactSet<>(list);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(list));
    }

    @Test
    public void testCollectionConstructorRejectsNull() {
        try {
            new CompactSet<String>((Collection<String>) null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testBuilderWithInvalidCompactSizeThrowsException() {
        try {
            CompactSet.builder()
                    .compactSize(1)          // invalid, must be >=2
                    .build();
            fail("Expected IllegalStateException because compactSize < 2");
        } catch (IllegalStateException e) {
            assertEquals("compactSize() must be >= 2", e.getMessage());
        }
    }

    /* -------------------------------------------------------------
     *  Basic Set operations
     * ------------------------------------------------------------- */

    @Test
    public void testAddAndContains() {
        CompactSet<Integer> set = new CompactSet<>();
        assertTrue(set.add(10));
        assertTrue(set.contains(10));
        // duplicate add returns false
        assertFalse(set.add(10));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemove() {
        CompactSet<String> set = new CompactSet<>();
        set.add("x");
        set.add("y");
        assertTrue(set.remove("x"));
        assertFalse(set.contains("x"));
        assertEquals(1, set.size());

        // removing absent element returns false
        assertFalse(set.remove("missing"));
    }

    @Test
    public void testClear() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testContainsAll() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));
        assertTrue(set.containsAll(Arrays.asList(2, 3)));
        assertFalse(set.containsAll(Arrays.asList(2, 5)));
    }

    @Test
    public void testAddAllReturnsModifiedFlag() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.addAll(Arrays.asList("a", "b")));
        // adding same elements again should return false (no modification)
        assertFalse(set.addAll(Arrays.asList("a", "b")));
    }

    @Test
    public void testRetainAll() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("red", "green", "blue"));
        boolean changed = set.retainAll(Arrays.asList("green", "blue"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertFalse(set.contains("red"));
    }

    @Test
    public void testRemoveAll() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        boolean changed = set.removeAll(Arrays.asList(2, 4, 6));
        assertTrue(changed);
        assertEquals(3, set.size());
        assertFalse(set.contains(2));
        assertFalse(set.contains(4));
        assertTrue(set.contains(6) == false); // 6 wasn't present
    }

    /* -------------------------------------------------------------
     *  Iterator and array conversion
     * ------------------------------------------------------------- */

    @Test
    public void testIteratorOrderInsertion() {
        CompactSet<String> set = CompactSet.builder()
                .insertionOrder()
                .build();
        set.addAll(Arrays.asList("first", "second", "third"));
        Iterator<String> it = set.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testIteratorOrderSorted() {
        CompactSet<Integer> set = CompactSet.builder()
                .sortedOrder()
                .build();
        set.addAll(Arrays.asList(30, 10, 20));
        Iterator<Integer> it = set.iterator();
        assertEquals(Integer.valueOf(10), it.next());
        assertEquals(Integer.valueOf(20), it.next());
        assertEquals(Integer.valueOf(30), it.next());
    }

    @Test
    public void testIteratorOrderReverse() {
        CompactSet<String> set = CompactSet.builder()
                .reverseOrder()
                .build();
        set.addAll(Arrays.asList("a", "c", "b"));
        Iterator<String> it = set.iterator();
        assertEquals("c", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
    }

    @Test
    public void testToArray() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("x", "y"));
        Object[] arr = set.toArray();
        assertEquals(2, arr.length);
        List<Object> list = Arrays.asList(arr);
        assertTrue(list.containsAll(Arrays.asList("x", "y")));
    }

    @Test
    public void testToArrayWithTypedArray() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(5, 7));
        Integer[] target = new Integer[5]; // larger than needed, should be filled and remaining null
        Integer[] result = set.toArray(target);
        assertSame(target, result);
        assertEquals(Integer.valueOf(5), result[0]);
        assertEquals(Integer.valueOf(7), result[1]);
        assertNull(result[2]); // per List.toArray contract
    }

    /* -------------------------------------------------------------
     *  Equality, hashCode and toString
     * ------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        CompactSet<String> set1 = new CompactSet<>();
        CompactSet<String> set2 = new CompactSet<>();
        set1.addAll(Arrays.asList("a", "b"));
        set2.addAll(Arrays.asList("b", "a"));
        assertTrue(set1.equals(set2));
        assertEquals(set1.hashCode(), set2.hashCode());
    }

    @Test
    public void testEqualsWithDifferentImplementation() {
        Set<String> hashSet = new HashSet<>(Arrays.asList("x", "y"));
        CompactSet<String> compactSet = new CompactSet<>();
        compactSet.addAll(Arrays.asList("y", "x"));
        assertTrue(compactSet.equals(hashSet));
        assertTrue(hashSet.equals(compactSet));
    }

    @Test
    public void testToStringMatchesUnderlyingKeySet() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("one", "two"));
        String expected = new LinkedHashSet<>(Arrays.asList("one", "two")).toString();
        // Under insertion order the string representation is deterministic
        assertEquals(expected, set.toString());
    }

    /* -------------------------------------------------------------
     *  Builder configuration tests (case sensitivity, ordering)
     * ------------------------------------------------------------- */

    @Test
    public void testCaseInsensitiveStringSet() {
        CompactSet<String> set = CompactSet.builder()
                .caseSensitive(false)
                .build();
        assertTrue(set.add("Hello"));
        // different case should be considered the same element
        assertFalse(set.add("hello"));
        assertTrue(set.contains("HELLO"));
        assertEquals(1, set.size());
    }

    @Test
    public void testCaseSensitiveStringSet() {
        CompactSet<String> set = CompactSet.builder()
                .caseSensitive(true)
                .build();
        assertTrue(set.add("Hello"));
        assertTrue(set.add("hello")); // distinct when case‑sensitive
        assertEquals(2, set.size());
        assertTrue(set.contains("Hello"));
        assertTrue(set.contains("hello"));
    }

    @Test
    public void testNoOrderUsesHashSetSemantics() {
        CompactSet<Integer> set = CompactSet.builder()
                .noOrder()
                .build();
        set.addAll(Arrays.asList(3, 1, 2));
        // order is unspecified; we only verify that all elements exist
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList(1, 2, 3)));
    }

    @Test
    public void testBuilderInheritanceOfCompactSize() {
        CompactSet<Integer> set = CompactSet.builder()
                .compactSize(80)
                .build();
        // No direct accessor for compactSize, but we can verify that construction succeeded
        assertNotNull(set);
        assertTrue(set.isEmpty());
    }

    @Test
    public void testBuilderSortedOrderRequiresComparable() {
        CompactSet<String> set = CompactSet.builder()
                .sortedOrder()
                .build();
        set.addAll(Arrays.asList("delta", "alpha", "charlie"));
        Iterator<String> it = set.iterator();
        assertEquals("alpha", it.next());
        assertEquals("charlie", it.next());
        assertEquals("delta", it.next());
    }

    @Test
    public void testBuilderReverseOrderRequiresComparable() {
        CompactSet<String> set = CompactSet.builder()
                .reverseOrder()
                .build();
        set.addAll(Arrays.asList("delta", "alpha", "charlie"));
        Iterator<String> it = set.iterator();
        assertEquals("delta", it.next());
        assertEquals("charlie", it.next());
        assertEquals("alpha", it.next());
    }

    /* -------------------------------------------------------------
     *  Edge cases for add/remove with null elements (if allowed)
     * ------------------------------------------------------------- */

    @Test
    public void testAddNullElement() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
    }

    /* -------------------------------------------------------------
     *  Verify that the underlying map is never exposed directly
     * ------------------------------------------------------------- */

    @Test
    public void testKeySetEqualityThroughSetInterface() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(10, 20, 30));
        Set<Integer> asSet = new HashSet<>(Arrays.asList(10, 20, 30));
        assertTrue(set.equals(asSet));
        assertTrue(asSet.equals(set));
    }
}

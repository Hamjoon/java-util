package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CaseInsensitiveSetTest {

    /* ---------- Constructor tests ---------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorNullThrowsNPE() {
        new CaseInsensitiveSet<String>(null);
    }

    @Test
    public void testCollectionConstructorCopiesElementsCaseInsensitively() {
        List<String> source = Arrays.asList("One", "TWO", "three", "ONE");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(source);
        assertEquals(3, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
        assertTrue(set.contains("THREE"));
    }

    @Test
    public void testCollectionConstructorWithSortedSetUsesTreeMapBacking() {
        SortedSet<String> sorted = new TreeSet<>(Arrays.asList("b", "a", "c"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(sorted);
        // TreeMap preserves natural ordering, so iteration should be a, b, c (original case)
        Iterator<String> it = set.iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testInitialCapacityConstructorDoesNotThrow() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>(10);
        assertTrue(set.isEmpty());
    }

    @Test
    public void testInitialCapacityAndLoadFactorConstructorDoesNotThrow() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>(10, 0.75f);
        assertTrue(set.isEmpty());
    }

    /* ---------- Basic Set Operations ---------- */

    @Test
    public void testAddAndContainsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertFalse(set.add("HELLO")); // duplicate, case‑insensitive
        assertTrue(set.contains("hello"));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddNonStringElements() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        assertTrue(set.add(123));
        assertTrue(set.add(123)); // duplicate non‑String should not be added again
        assertTrue(set.add("Apple"));
        assertTrue(set.add("apple")); // duplicate case‑insensitive string
        assertEquals(2, set.size());
        assertTrue(set.contains(123));
        assertTrue(set.contains("APPLE"));
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("World");
        assertTrue(set.remove("world"));
        assertFalse(set.contains("WORLD"));
        assertEquals(0, set.size());
    }

    @Test
    public void testRemoveNonStringElement() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add(456);
        assertTrue(set.remove(456));
        assertFalse(set.remove(456)); // already removed
        assertEquals(0, set.size());
    }

    @Test
    public void testClearEmptiesSet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* ---------- Bulk Operations ---------- */

    @Test
    public void testAddAllReturnsTrueWhenChanged() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> toAdd = Arrays.asList("x", "y", "z");
        assertTrue(set.addAll(toAdd));
        assertEquals(3, set.size());
    }

    @Test
    public void testAddAllReturnsFalseWhenNoChange() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("a"));
        assertFalse(set.addAll(Collections.singletonList("A"))); // already present case‑insensitively
        assertEquals(1, set.size());
    }

    @Test
    public void testContainsAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("one", "two"));
        assertTrue(set.containsAll(Arrays.asList("ONE", "Two")));
        assertFalse(set.containsAll(Arrays.asList("ONE", "Three")));
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("a", "b", "c"));
        boolean changed = set.retainAll(Arrays.asList("B", "c"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("b"));
        assertTrue(set.contains("C"));
        assertFalse(set.contains("a"));
    }

    @Test
    public void testRetainAllNoChangeWhenAllPresent() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("x", "y"));
        boolean changed = set.retainAll(Arrays.asList("X", "Y"));
        assertFalse(changed);
        assertEquals(2, set.size());
    }

    @Test
    public void testRemoveAllRemovesSpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("alpha", "beta", "gamma"));
        boolean changed = set.removeAll(Arrays.asList("ALPHA", "delta"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertFalse(set.contains("alpha"));
        assertTrue(set.contains("beta"));
    }

    @Test
    public void testRemoveAllReturnsFalseWhenNothingRemoved() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("one"));
        boolean changed = set.removeAll(Collections.singletonList("two"));
        assertFalse(changed);
        assertEquals(1, set.size());
    }

    /* ---------- Iterator and Array Conversions ---------- */

    @Test
    public void testIteratorPreservesInsertionOrder() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("first");
        set.add("second");
        set.add("third");
        Iterator<String> it = set.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testToArrayReturnsAllElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("a", "b"));
        Object[] arr = set.toArray();
        assertThat(Arrays.asList(arr), containsInAnyOrder("a", "b"));
    }

    @Test
    public void testToArrayTypedWithExactSize() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("x", "y"));
        String[] target = new String[2];
        String[] result = set.toArray(target);
        assertSame(target, result);
        assertArrayEquals(new String[]{"x", "y"}, result);
    }

    @Test
    public void testToArrayTypedWithLargerArrayKeepsExtraSlotNull() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Collections.singletonList("solo"));
        String[] target = new String[3];
        target[1] = "preserve";
        String[] result = set.toArray(target);
        assertSame(target, result);
        assertEquals("solo", result[0]);
        assertNull(result[1]); // spec: extra slots set to null
        assertNull(result[2]);
    }

    @Test(expected = NullPointerException.class)
    public void testToArrayTypedNullArrayThrowsNPE() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.toArray((String[]) null);
    }

    @Test(expected = ArrayStoreException.class)
    public void testToArrayTypedWrongComponentTypeThrowsArrayStoreException() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Collections.singletonList("test"));
        Integer[] wrong = new Integer[1];
        set.toArray(wrong);
    }

    /* ---------- Equality, HashCode, and String Representation ---------- */

    @Test
    public void testEqualsAndHashCodeWithCaseInsensitiveContents() {
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>(Arrays.asList("Apple", "Banana"));
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>(Arrays.asList("APPLE", "banana"));
        assertEquals(set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());
    }

    @Test
    public void testEqualsWithDifferentTypesAndElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Collections.singletonList("foo"));
        assertNotEquals(set, "foo");
        assertNotEquals(set, null);
        Set<String> other = new HashSet<>(Collections.singletonList("foo"));
        assertEquals(set, other); // Set interface equality should hold
    }

    @Test
    public void testToStringPreservesOriginalCaseAndOrder() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("First");
        set.add("second");
        set.add("THIRD");
        assertEquals("[First, second, THIRD]", set.toString());
    }

    /* ---------- Deprecated plus/minus methods ---------- */

    @Test
    public void testDeprecatedPlusAddsElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.plus("Alpha");
        set.plus(Arrays.asList("Beta", "Gamma"));
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("alpha", "beta", "gamma")));
    }

    @Test
    public void testDeprecatedMinusRemovesElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Arrays.asList("one", "two", "three"));
        set.minus("TWO");
        set.minus(Arrays.asList("ONE", "four"));
        assertEquals(1, set.size());
        assertTrue(set.contains("three"));
    }

    /* ---------- Edge Cases ---------- */

    @Test
    public void testAddNullElement() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        // Adding null again should not change size
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveNullElement() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add(null);
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(0, set.size());
    }

    @Test
    public void testContainsNullWhenNotPresent() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertFalse(set.contains(null));
    }

    @Test
    public void testRetainAllWithNullCollectionThrowsNPE() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        try {
            set.retainAll(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testRemoveAllWithNullCollectionThrowsNPE() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        try {
            set.removeAll(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testAddAllWithNullCollectionThrowsNPE() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        try {
            set.addAll(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testContainsAllWithNullCollectionThrowsNPE() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        try {
            set.containsAll(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }
}

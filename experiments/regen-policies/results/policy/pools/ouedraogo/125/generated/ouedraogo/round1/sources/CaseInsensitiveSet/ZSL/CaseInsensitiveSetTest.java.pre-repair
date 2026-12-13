package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;

import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveSetTest {

    private CaseInsensitiveSet<String> set;

    @Before
    public void setUp() {
        set = new CaseInsensitiveSet<>();
    }

    /* ---------- Constructor Tests ---------- */

    @Test
    public void defaultConstructorCreatesEmptySet() {
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void constructorFromCollectionCopiesElementsCaseInsensitive() {
        List<String> source = Arrays.asList("One", "TWO", "three", "ONE", "Two");
        CaseInsensitiveSet<String> fromCollection = new CaseInsensitiveSet<>(source);
        // "One"/"ONE" and "TWO"/"Two" should be deduplicated case‑insensitively
        assertEquals(3, fromCollection.size());
        assertTrue(fromCollection.contains("one"));
        assertTrue(fromCollection.contains("two"));
        assertTrue(fromCollection.contains("THREE"));
        // Original case of first occurrence should be preserved in iteration
        Iterator<String> it = fromCollection.iterator();
        assertEquals("One", it.next());
        assertEquals("TWO", it.next());
        assertEquals("three", it.next());
    }

    @Test(expected = NullPointerException.class)
    public void constructorFromNullCollectionThrowsNPE() {
        new CaseInsensitiveSet<String>(null);
    }

    @Test
    public void constructorWithBackingMapUsesProvidedMap() {
        Map<String, Object> backing = new HashMap<>();
        CaseInsensitiveSet<String> custom = new CaseInsensitiveSet<>(Arrays.asList("A", "b"), backing);
        assertEquals(2, custom.size());
        // underlying map should be the same instance
        assertSame(backing, getInternalMap(custom));
    }

    @Test
    public void constructorWithInitialCapacityCreatesEmptySet() {
        CaseInsensitiveSet<String> capSet = new CaseInsensitiveSet<>(10);
        assertTrue(capSet.isEmpty());
        assertEquals(0, capSet.size());
    }

    @Test
    public void constructorWithInitialCapacityAndLoadFactorCreatesEmptySet() {
        CaseInsensitiveSet<String> capSet = new CaseInsensitiveSet<>(5, 0.75f);
        assertTrue(capSet.isEmpty());
        assertEquals(0, capSet.size());
    }

    /* ---------- Basic Operations ---------- */

    @Test
    public void addInsertsElementAndPreservesCase() {
        assertTrue(set.add("Hello"));
        assertTrue(set.contains("hello"));
        assertEquals(1, set.size());
        assertEquals("[Hello]", set.toString());
    }

    @Test
    public void addDuplicateDifferentCaseDoesNotChangeSet() {
        set.add("World");
        assertFalse(set.add("world")); // duplicate case‑insensitively
        assertEquals(1, set.size());
    }

    @Test
    public void removeDeletesElementCaseInsensitively() {
        set.add("Test");
        assertTrue(set.remove("test"));
        assertFalse(set.contains("Test"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void removeNonExistingReturnsFalse() {
        set.add("Alpha");
        assertFalse(set.remove("Beta"));
        assertEquals(1, set.size());
    }

    @Test
    public void containsWorksCaseInsensitively() {
        set.add("MiXeD");
        assertTrue(set.contains("mixed"));
        assertTrue(set.contains("MIXED"));
    }

    @Test
    public void iteratorReturnsElementsInInsertionOrderPreservingCase() {
        set.add("first");
        set.add("SECOND");
        set.add("Third");
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertThat(iterated, contains("first", "SECOND", "Third"));
    }

    @Test
    public void toArrayReturnsCorrectContents() {
        set.add("a");
        set.add("B");
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"a", "B"}, arr);
    }

    @Test
    public void toArrayTypedReturnsCorrectContents() {
        set.add("x");
        set.add("Y");
        String[] arr = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"x", "Y"}, arr);
    }

    @Test(expected = NullPointerException.class)
    public void toArrayTypedNullArrayThrowsNPE() {
        set.toArray(null);
    }

    /* ---------- Bulk Operations ---------- */

    @Test
    public void addAllAddsAllUniqueElementsCaseInsensitively() {
        List<String> list = Arrays.asList("one", "Two", "ONE", "two");
        assertTrue(set.addAll(list));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("ONE", "two")));
    }

    @Test(expected = NullPointerException.class)
    public void addAllNullCollectionThrowsNPE() {
        set.addAll(null);
    }

    @Test
    public void containsAllWorksCaseInsensitively() {
        set.addAll(Arrays.asList("alpha", "BETA"));
        assertTrue(set.containsAll(Arrays.asList("ALPHA", "beta")));
        assertFalse(set.containsAll(Arrays.asList("alpha", "gamma")));
    }

    @Test
    public void retainAllKeepsOnlySpecifiedElements() {
        set.addAll(Arrays.asList("a", "B", "c"));
        boolean changed = set.retainAll(Arrays.asList("A", "c"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("c"));
        assertFalse(set.contains("B"));
    }

    @Test
    public void retainAllNoChangeWhenAllPresent() {
        set.addAll(Arrays.asList("x", "Y"));
        boolean changed = set.retainAll(Arrays.asList("X", "y"));
        assertFalse(changed);
        assertEquals(2, set.size());
    }

    @Test
    public void removeAllDeletesSpecifiedElementsCaseInsensitively() {
        set.addAll(Arrays.asList("one", "Two", "three"));
        boolean changed = set.removeAll(Arrays.asList("ONE", "three"));
        assertTrue(changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("Two"));
    }

    @Test
    public void removeAllNoChangeWhenNoneMatch() {
        set.addAll(Arrays.asList("a", "b"));
        boolean changed = set.removeAll(Arrays.asList("c", "D"));
        assertFalse(changed);
        assertEquals(2, set.size());
    }

    @Test
    public void clearEmptiesSet() {
        set.addAll(Arrays.asList("foo", "bar"));
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* ---------- Equality & Hashing ---------- */

    @Test
    public void equalsConsidersCaseInsensitiveContent() {
        CaseInsensitiveSet<String> s1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> s2 = new CaseInsensitiveSet<>();
        s1.addAll(Arrays.asList("One", "TWO"));
        s2.addAll(Arrays.asList("one", "two"));
        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1));
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void equalsReturnsFalseForDifferentContent() {
        set.add("a");
        CaseInsensitiveSet<String> other = new CaseInsensitiveSet<>();
        other.add("b");
        assertFalse(set.equals(other));
    }

    @Test
    public void equalsReturnsTrueForSameInstance() {
        assertTrue(set.equals(set));
    }

    @Test
    public void equalsReturnsFalseForNonSetObject() {
        assertFalse(set.equals("not a set"));
    }

    /* ---------- Deprecated Plus/Minus ---------- */

    @Test
    public void plusAddsElementsAndReturnsSelf() {
        Set<String> result = set.plus(Arrays.asList("x", "Y"));
        assertSame(set, result);
        assertEquals(2, set.size());
        assertTrue(set.contains("X"));
        assertTrue(set.contains("y"));
    }

    @Test
    public void plusSingleObjectAddsAndReturnsSelf() {
        Set<String> result = set.plus("single");
        assertSame(set, result);
        assertTrue(set.contains("SINGLE"));
        assertEquals(1, set.size());
    }

    @Test
    public void minusRemovesElementsFromIterable() {
        set.addAll(Arrays.asList("a", "b", "c"));
        Set<String> result = set.minus(Arrays.asList("A", "C"));
        assertSame(set, result);
        assertEquals(1, set.size());
        assertTrue(set.contains("b"));
    }

    @Test
    public void minusSingleObjectRemovesAndReturnsSelf() {
        set.addAll(Arrays.asList("foo", "bar"));
        Set<String> result = set.minus("FOO");
        assertSame(set, result);
        assertFalse(set.contains("foo"));
        assertEquals(1, set.size());
    }

    /* ---------- Mixed Type Support ---------- */

    @Test
    public void setHandlesMixedTypesCorrectly() {
        CaseInsensitiveSet<Object> mixed = new CaseInsensitiveSet<>();
        mixed.add("Apple");
        mixed.add(123);
        mixed.add("apple"); // duplicate string case‑insensitively
        assertEquals(2, mixed.size());
        assertTrue(mixed.contains("APPLE"));
        assertTrue(mixed.contains(123));
    }

    /* ---------- Helper to Access Internal Map (Reflection) ---------- */

    /**
     * Uses reflection to fetch the private {@code map} field from a {@link CaseInsensitiveSet}
     * instance. This is solely for testing that the constructor which receives a backing map
     * actually stores the exact map instance supplied.
     */
    @SuppressWarnings("unchecked")
    private static <K> Map<K, Object> getInternalMap(CaseInsensitiveSet<K> set) {
        try {
            java.lang.reflect.Field f = CaseInsensitiveSet.class.getDeclaredField("map");
            f.setAccessible(true);
            return (Map<K, Object>) f.get(set);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

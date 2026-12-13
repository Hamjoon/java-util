package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CaseInsensitiveSetTest {

    /* ---------- Constructors ---------- */

    @Test
    public void defaultConstructorCreatesEmptySet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test(expected = NullPointerException.class)
    public void collectionConstructorRejectsNull() {
        new CaseInsensitiveSet<>(null);
    }

    @Test
    public void collectionConstructorCopiesElements() {
        List<String> list = Arrays.asList("One", "Two", "Three");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(list);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(list));
    }

    @Test
    public void collectionConstructorHandlesCaseInsensitiveDupes() {
        List<String> list = Arrays.asList("Hello", "hello", "HELLO");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(list);
        assertEquals(1, set.size());
        assertTrue(set.contains("HeLLo"));
        // Original case preserved (first occurrence)
        assertEquals("[Hello]", set.toString());
    }

    @Test
    public void sortedSetConstructorUsesTreeMapBacking() {
        SortedSet<String> sorted = new TreeSet<>(Arrays.asList("b", "a", "c"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(sorted);
        // TreeMap preserves natural order, so iteration order should be a,b,c
        assertEquals("[a, b, c]", set.toString());
    }

    @Test
    public void constructorWithInitialCapacity() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(10);
        assertTrue(set.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorWithNegativeCapacityThrows() {
        new CaseInsensitiveSet<>(-5);
    }

    @Test
    public void constructorWithBackingMapUsesProvidedMap() {
        Map<String, Object> backing = new HashMap<>();
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Collections.singletonList("X"), backing);
        assertTrue(set.contains("x")); // case‑insensitive check works because element added via addAll
        assertEquals(1, backing.size()); // backing map received the entry
        assertTrue(backing.containsKey("X"));
    }

    /* ---------- Basic Set Operations ---------- */

    @Test
    public void addAndContainsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertFalse(set.add("hello")); // duplicate, case‑insensitive
        assertEquals(1, set.size());
        assertTrue(set.contains("HELLO"));
        assertTrue(set.contains("hello"));
    }

    @Test
    public void addNonStringElements() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        assertTrue(set.add(123));
        assertTrue(set.add(123)); // Integer equality is normal, duplicates not added
        assertEquals(1, set.size());
        assertTrue(set.contains(123));
    }

    @Test
    public void removeCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("World");
        assertTrue(set.remove("world"));
        assertFalse(set.contains("World"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void removeNonStringElement() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add(456);
        assertTrue(set.remove(456));
        assertFalse(set.contains(456));
    }

    @Test
    public void clearEmptiesSet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* ---------- Bulk Operations ---------- */

    @Test
    public void addAllHandlesDuplicatesCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> list = Arrays.asList("One", "ONE", "two");
        assertTrue(set.addAll(list));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("one", "TWO")));
    }

    @Test
    public void containsAllWorks() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("alpha", "beta"));
        assertTrue(set.containsAll(Arrays.asList("ALPHA", "Beta")));
        assertFalse(set.containsAll(Arrays.asList("alpha", "gamma")));
    }

    @Test
    public void retainAllKeepsOnlySpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("A", "B", "C"));
        boolean changed = set.retainAll(Arrays.asList("b", "d"));
        assertTrue(changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("B"));
        assertFalse(set.contains("A"));
        assertFalse(set.contains("C"));
    }

    @Test
    public void retainAllNoChangeWhenAllPresent() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("x", "y"));
        boolean changed = set.retainAll(Arrays.asList("X", "Y", "Z"));
        assertFalse(changed);
        assertEquals(2, set.size());
    }

    @Test
    public void removeAllEliminatesSpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("red", "green", "blue"));
        boolean changed = set.removeAll(Arrays.asList("GREEN", "yellow"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertFalse(set.contains("green"));
        assertTrue(set.containsAll(Arrays.asList("red", "blue")));
    }

    @Test
    public void removeAllNoChangeWhenNoneMatch() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("cat", "dog"));
        boolean changed = set.removeAll(Arrays.asList("mouse"));
        assertFalse(changed);
        assertEquals(2, set.size());
    }

    /* ---------- Iterator & Array Conversions ---------- */

    @Test
    public void iteratorPreservesInsertionOrderAndOriginalCase() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("First", "second", "THIRD"));
        Iterator<String> it = set.iterator();
        assertEquals("First", it.next());
        assertEquals("second", it.next());
        assertEquals("THIRD", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void toArrayReturnsAllElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("x", "y"));
        Object[] array = set.toArray();
        assertThat(Arrays.asList(array), containsInAnyOrder("x", "y"));
    }

    @Test
    public void toArrayTypedReturnsCorrectRuntimeType() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("one", "two"));
        String[] a = set.toArray(new String[0]);
        assertThat(Arrays.asList(a), containsInAnyOrder("one", "two"));
        assertEquals(String.class, a.getClass().getComponentType());
    }

    @Test(expected = NullPointerException.class)
    public void toArrayTypedThrowsNPEWhenArrayIsNull() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.toArray(null);
    }

    /* ---------- Equality, Hashing, and String Representation ---------- */

    @Test
    public void equalsIsCaseInsensitiveAndOrderIndependent() {
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.addAll(Arrays.asList("Apple", "Banana"));
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.addAll(Arrays.asList("banana", "APPLE"));
        assertEquals(set1, set2);
        assertEquals(set2, set1);
    }

    @Test
    public void equalsWithDifferentTypesReturnsFalse() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("test");
        assertNotEquals(set, "test");
        assertNotEquals(set, new ArrayList<>());
    }

    @Test
    public void hashCodeConsistentWithEquals() {
        CaseInsensitiveSet<String> s1 = new CaseInsensitiveSet<>();
        s1.addAll(Arrays.asList("a", "B"));
        CaseInsensitiveSet<String> s2 = new CaseInsensitiveSet<>();
        s2.addAll(Arrays.asList("A", "b"));
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void toStringPreservesOriginalCaseAndOrder() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("First", "second", "THIRD"));
        assertEquals("[First, second, THIRD]", set.toString());
    }

    /* ---------- Deprecated Convenience Methods ---------- */

    @Test
    public void deprecatedPlusAddsElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.plus("alpha");
        assertTrue(set.contains("ALPHA"));
        set.plus(Arrays.asList("beta", "BETA"));
        assertEquals(2, set.size());
        assertTrue(set.contains("beta"));
    }

    @Test
    public void deprecatedMinusRemovesElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("one", "two"));
        set.minus("ONE");
        assertFalse(set.contains("one"));
        assertEquals(1, set.size());
        set.minus(Arrays.asList("TWO", "three"));
        assertTrue(set.isEmpty());
    }
}

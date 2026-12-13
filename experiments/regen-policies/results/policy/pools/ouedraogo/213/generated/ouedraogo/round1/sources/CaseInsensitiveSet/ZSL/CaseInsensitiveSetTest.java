package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Comprehensive JUnit‑4 test suite for {@link CaseInsensitiveSet}.
 * Covers all public methods, constructors and the deprecated fluent API.
 */
public class CaseInsensitiveSetTest {

    /* ---------------------------------------------------------------------- */
    /*  Constructors                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void defaultConstructorCreatesEmptySet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void constructorWithInitialCapacityCreatesEmptySet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(10);
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorWithNegativeCapacityThrows() {
        new CaseInsensitiveSet<String>(-5);
    }

    @Test
    public void constructorWithCapacityAndLoadFactorCreatesEmptySet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(10, 0.75f);
        assertTrue(set.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorWithNegativeLoadFactorThrows() {
        new CaseInsensitiveSet<String>(10, -0.1f);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullCollectionThrows() {
        new CaseInsensitiveSet<String>((Collection<String>) null);
    }

    @Test
    public void constructorFromCollectionPreservesInsertionOrder() {
        List<String> input = new ArrayList<>();
        input.add("b");
        input.add("a");
        input.add("c");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(input);
        Iterator<String> it = set.iterator();
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertEquals("c", it.next());
    }

    @Test
    public void constructorFromSortedSetProvidesSortedIteration() {
        TreeSet<String> tree = new TreeSet<>();
        tree.add("b");
        tree.add("a");
        tree.add("c");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(tree);
        Iterator<String> it = set.iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
    }

    @Test
    public void constructorWithExplicitBackingMapUsesGivenMap() {
        // Use a ConcurrentSkipListSet as source and a ConcurrentSkipListMap as explicit backing map.
        ConcurrentSkipListSet<String> source = new ConcurrentSkipListSet<>();
        source.add("x");
        source.add("y");

        // Explicit backing map (a TreeMap wrapped by CaseInsensitiveMap internally)
        java.util.Map<String, Object> backingMap = new java.util.TreeMap<>();

        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(source, backingMap);
        assertThat(set, containsInAnyOrder("x", "y"));
        // Verify that the map instance we passed is indeed the backing map
        assertSame(backingMap, getInternalMap(set));
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic Set Operations                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void addAndContainsAreCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertFalse(set.add("hello")); // duplicate, case‑insensitive
        assertTrue(set.contains("HELLO"));
        assertEquals(1, set.size());
    }

    @Test
    public void addNonStringElementsWorksNormally() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Apple"));
        assertTrue(set.add(123));
        assertFalse(set.add("apple")); // duplicate string, case‑insensitive
        assertTrue(set.contains(123));
        assertEquals(2, set.size());
    }

    @Test
    public void removeIsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("World");
        assertTrue(set.remove("world"));
        assertFalse(set.contains("WORLD"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void iteratorPreservesOriginalCase() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("First");
        set.add("second");
        set.add("THIRD");
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertThat(iterated, contains("First", "second", "THIRD"));
    }

    @Test
    public void toArrayReturnsElementsInInsertionOrder() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("c");
        set.add("a");
        set.add("b");
        Object[] array = set.toArray();
        assertArrayEquals(new Object[]{"c", "a", "b"}, array);
    }

    @Test
    public void toArrayWithTypedArrayWorks() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("x");
        set.add("y");
        String[] target = new String[2];
        String[] result = set.toArray(target);
        assertSame(target, result);
        assertArrayEquals(new String[]{"x", "y"}, result);
    }

    @Test
    public void addAllAddsOnlyUniqueElementsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> list = List.of("one", "Two", "ONE", "two", "Three");
        assertTrue(set.addAll(list));
        assertEquals(3, set.size());
        assertTrue(set.containsAll(List.of("one", "two", "Three")));
    }

    @Test
    public void containsAllHonorsCaseInsensitivity() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(List.of("alpha", "beta"));
        assertTrue(set.containsAll(List.of("ALPHA", "Beta")));
        assertFalse(set.containsAll(List.of("alpha", "gamma")));
    }

    @Test
    public void retainAllKeepsOnlySpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(List.of("a", "b", "c"));
        boolean changed = set.retainAll(List.of("B", "d"));
        assertTrue(changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("b"));
    }

    @Test
    public void retainAllWithNoChangesReturnsFalse() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(List.of("x", "y"));
        boolean changed = set.retainAll(List.of("X", "Y"));
        assertFalse(changed);
        assertEquals(2, set.size());
    }

    @Test
    public void removeAllRemovesSpecifiedElementsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(List.of("a", "b", "c"));
        boolean changed = set.removeAll(List.of("B", "C"));
        assertTrue(changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("a"));
    }

    @Test
    public void removeAllWhenNoElementsRemovedReturnsFalse() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(List.of("p", "q"));
        boolean changed = set.removeAll(List.of("x", "y"));
        assertFalse(changed);
        assertEquals(2, set.size());
    }

    @Test
    public void clearEmptiesTheSet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(List.of("one", "two"));
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  Equality, HashCode and toString                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void equalsConsidersCaseInsensitiveContent() {
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.addAll(List.of("Hello", "World"));
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.addAll(List.of("hello", "world"));
        assertTrue(set1.equals(set2));
        assertTrue(set2.equals(set1));
    }

    @Test
    public void equalsReturnsFalseForDifferentSizesOrElements() {
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.addAll(List.of("a", "b"));
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.addAll(List.of("a"));
        assertFalse(set1.equals(set2));
        set2.add("c");
        assertFalse(set1.equals(set2));
    }

    @Test
    public void hashCodeIsConsistentWithEquals() {
        CaseInsensitiveSet<String> s1 = new CaseInsensitiveSet<>();
        s1.addAll(List.of("Foo", "Bar"));
        CaseInsensitiveSet<String> s2 = new CaseInsensitiveSet<>();
        s2.addAll(List.of("foo", "bar"));
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void toStringPreservesOriginalCaseAndOrder() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("First");
        set.add("second");
        set.add("THIRD");
        assertEquals("[First, second, THIRD]", set.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  Deprecated Fluent API                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void deprecatedPlusAddsElementsAndReturnsSelf() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> toAdd = List.of("alpha", "beta");
        CaseInsensitiveSet<String> returned = (CaseInsensitiveSet<String>) set.plus(toAdd);
        assertSame(set, returned);
        assertTrue(set.containsAll(toAdd));
    }

    @Test
    public void deprecatedMinusRemovesElementsAndReturnsSelf() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(List.of("one", "two", "three"));
        List<String> toRemove = List.of("TWO", "four");
        CaseInsensitiveSet<String> returned = (CaseInsensitiveSet<String>) set.minus(toRemove);
        assertSame(set, returned);
        assertFalse(set.contains("two"));
        assertTrue(set.contains("one"));
        assertTrue(set.contains("three"));
    }

    @Test
    public void deprecatedPlusSingleObjectWorks() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.plus("single");
        assertTrue(set.contains("SINGLE"));
        assertEquals(1, set.size());
    }

    @Test
    public void deprecatedMinusSingleObjectWorks() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("removeMe");
        set.minus("REMOVEME");
        assertFalse(set.contains("removeMe"));
        assertTrue(set.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /*  Helper to expose the private backing map for verification purposes   */
    /* ---------------------------------------------------------------------- */

    /**
     * Reflectively obtains the private {@code map} field from a {@link CaseInsensitiveSet}
     * instance. This helper is used only in the {@code constructorWithExplicitBackingMapUsesGivenMap}
     * test to verify that the provided map instance is indeed used as the backing store.
     *
     * @param set the set whose internal map should be returned
     * @return the internal map instance
     */
    @SuppressWarnings("unchecked")
    private static <E> java.util.Map<E, Object> getInternalMap(CaseInsensitiveSet<E> set) {
        try {
            java.lang.reflect.Field f = CaseInsensitiveSet.class.getDeclaredField("map");
            f.setAccessible(true);
            return (java.util.Map<E, Object>) f.get(set);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;

public class CaseInsensitiveSetTest {

    /* ---------------------------------------------------------------------- */
    /*  Basic constructor tests                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testConstructorWithInitialCapacity() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(10);
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testConstructorWithInitialCapacityAndLoadFactor() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(10, 0.75f);
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testConstructorFromSortedSetUsesTreeMapBacking() {
        SortedSet<String> source = new TreeSet<>(Arrays.asList("Apple", "Banana", "Cherry"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(source);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(source));
        // Ensure the original case is preserved in iteration
        Iterator<String> it = set.iterator();
        assertEquals("Apple", it.next());
        assertEquals("Banana", it.next());
        assertEquals("Cherry", it.next());
    }

    @Test
    public void testConstructorFromConcurrentSkipListSetUsesConcurrentMapBacking() {
        Set<String> source = new ConcurrentSkipListSet<>(Arrays.asList("Alpha", "Beta"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(source);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(source));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrowsNPE() {
        new CaseInsensitiveSet<String>((Collection<String>) null);
    }

    /* ---------------------------------------------------------------------- */
    /*  add / contains / remove basic behaviour                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAndContainsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        // Different case should be considered the same element
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("HeLLo"));
        // The iterator returns the original string with original case
        assertEquals("Hello", set.iterator().next());
    }

    @Test
    public void testAddDuplicateReturnsFalse() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("World"));
        // Adding the same word with different case does not change size
        assertFalse(set.add("world"));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Test");
        assertTrue(set.remove("test"));
        assertFalse(set.contains("TEST"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRemoveNonExistingReturnsFalse() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Exists");
        assertFalse(set.remove("Missing"));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddNullElement() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        // Removing null should work as well
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddNonStringElement() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        Integer num = 42;
        assertTrue(set.add(num));
        assertTrue(set.contains(42));
        // Adding another Integer with same value should be considered duplicate
        assertFalse(set.add(42));
        assertEquals(1, set.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  Collection based operations                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAllWithMixedCaseStrings() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> list = Arrays.asList("One", "two", "ONE", "Two");
        assertTrue(set.addAll(list));
        // Only two distinct case‑insensitive values should be present
        assertEquals(2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("TWO"));
    }

    @Test
    public void testAddAllReturnsFalseWhenNoNewElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b"));
        assertFalse(set.addAll(Arrays.asList("A", "B")));
    }

    @Test
    public void testContainsAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("Alpha", "Beta", "Gamma"));
        assertTrue(set.containsAll(Arrays.asList("alpha", "BETA")));
        assertFalse(set.containsAll(Arrays.asList("alpha", "Delta")));
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("keep1", "keep2", "discard"));
        boolean changed = set.retainAll(Arrays.asList("KEEP1", "keep2"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("keep1"));
        assertTrue(set.contains("keep2"));
        assertFalse(set.contains("discard"));
    }

    @Test
    public void testRetainAllWhenNoChange() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b"));
        boolean changed = set.retainAll(Arrays.asList("A", "B"));
        assertFalse(changed);
    }

    @Test
    public void testRemoveAllRemovesSpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        boolean changed = set.removeAll(Arrays.asList("X", "Z"));
        assertTrue(changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("y"));
    }

    @Test
    public void testRemoveAllWhenNoElementsRemoved() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("p", "q"));
        boolean changed = set.removeAll(Arrays.asList("r"));
        assertFalse(changed);
        assertEquals(2, set.size());
    }

    @Test
    public void testClearEmptiesSet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  toArray variants                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToArrayReturnsObjectArrayPreservingCase() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("First", "Second"));
        Object[] array = set.toArray();
        assertEquals(2, array.length);
        List<String> asList = Arrays.asList("First", "Second");
        assertTrue(asList.contains(array[0]));
        assertTrue(asList.contains(array[1]));
    }

    @Test
    public void testToArrayTyped() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two"));
        String[] a = new String[0];
        String[] array = set.toArray(a);
        assertEquals(2, array.length);
        List<String> expected = Arrays.asList("One", "Two");
        assertTrue(expected.contains(array[0]));
        assertTrue(expected.contains(array[1]));
    }

    /* ---------------------------------------------------------------------- */
    /*  hashCode and equals                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHashCodeIsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("Apple", "banana", "CHERRY"));
        // Compute expected hash using StringUtilities.hashCodeIgnoreCase (same logic)
        int expected = 0;
        for (String s : Arrays.asList("Apple", "banana", "CHERRY")) {
            expected += StringUtilities.hashCodeIgnoreCase(s);
        }
        assertEquals(expected, set.hashCode());
    }

    @Test
    public void testEqualsWithSameElementsDifferentCase() {
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.addAll(Arrays.asList("dog", "cat"));
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.addAll(Arrays.asList("DOG", "CAT"));
        assertEquals(set1, set2);
        assertEquals(set2, set1);
    }

    @Test
    public void testEqualsWithDifferentSizes() {
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.addAll(Arrays.asList("a", "b"));
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.addAll(Collections.singletonList("a"));
        assertNotEquals(set1, set2);
    }

    @Test
    public void testEqualsWithNonSetObjectReturnsFalse() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("value");
        assertNotEquals(set, "not a set");
    }

    @Test
    public void testEqualsWithItself() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("self");
        assertEquals(set, set);
    }

    /* ---------------------------------------------------------------------- */
    /*  Deprecated plus/minus methods (basic sanity)                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDeprecatedPlusAndMinus() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.plus(Arrays.asList("a", "b"));
        assertTrue(set.containsAll(Arrays.asList("A", "B")));
        set.minus(Arrays.asList("A"));
        assertFalse(set.contains("a"));
        assertTrue(set.contains("b"));
    }

    @Test
    public void testDeprecatedPlusSingleAndMinusSingle() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.plus("single");
        assertTrue(set.contains("SINGLE"));
        set.minus("SINGLE");
        assertFalse(set.contains("single"));
    }

    /* ---------------------------------------------------------------------- */
    /*  toString representation                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringShowsElementsInBracketForm() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("x", "y"));
        String s = set.toString();
        assertTrue(s.startsWith("["));
        assertTrue(s.endsWith("]"));
        assertTrue(s.contains("x"));
        assertTrue(s.contains("y"));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;

public class CaseInsensitiveSetTest {

    /* -------------------- Constructor Tests -------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testConstructorWithCollectionAddsAllElements() {
        List<String> list = Arrays.asList("One", "Two", "Three");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(list);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(list));
    }

    @Test
    public void testConstructorWithSortedSetUsesTreeMapBacking() {
        SortedSet<String> sorted = new TreeSet<>(Arrays.asList("a", "b", "c"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(sorted);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(sorted));
    }

    @Test
    public void testConstructorWithConcurrentSkipListSetUsesConcurrentMapBacking() {
        Set<String> concurrent = new ConcurrentSkipListSet<>(Arrays.asList("x", "y"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(concurrent);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(concurrent));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrowsNPE() {
        new CaseInsensitiveSet<String>((Collection<String>) null);
    }

    @Test
    public void testConstructorWithBackingMapAndSource() {
        Map<String, Object> backing = new HashMap<>();
        List<String> source = Arrays.asList("alpha", "beta");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(source, backing);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(source));
        // Verify that the supplied map is indeed the backing map (by reference)
        assertSame(backing, getInternalMap(set));
    }

    @Test
    public void testConstructorWithInitialCapacity() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>(10);
        assertTrue(set.isEmpty());
        set.add(5);
        assertTrue(set.contains(5));
    }

    @Test
    public void testConstructorWithInitialCapacityAndLoadFactor() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>(5, 0.75f);
        assertTrue(set.isEmpty());
        set.add(42);
        assertTrue(set.contains(42));
    }

    /* -------------------- Basic Set Operations -------------------- */

    @Test
    public void testAddAndContainsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("HeLLo"));
        // Adding duplicate (different case) should not change size
        assertFalse(set.add("HELLO"));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddNullElement() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        // Adding null again should not increase size
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveElement() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Test");
        assertTrue(set.remove("test"));
        assertFalse(set.contains("Test"));
        assertEquals(0, set.size());
    }

    @Test
    public void testRemoveNullElement() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add(null);
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(0, set.size());
    }

    @Test
    public void testContainsAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));
        assertTrue(set.containsAll(Arrays.asList("one", "THREE")));
        assertFalse(set.containsAll(Arrays.asList("one", "four")));
    }

    @Test
    public void testAddAllDuplicatesAndCaseInsensitivity() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> list = Arrays.asList("Apple", "apple", "Banana");
        assertTrue(set.addAll(list));
        // "Apple" and "apple" should be considered the same element
        assertEquals(2, set.size());
        assertTrue(set.contains("APPLE"));
        assertTrue(set.contains("banana"));
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", "c", "d"));
        // Retain "B" (different case) and "c"
        boolean changed = set.retainAll(Arrays.asList("B", "c"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("b"));
        assertTrue(set.contains("c"));
        assertFalse(set.contains("a"));
        assertFalse(set.contains("d"));
    }

    @Test
    public void testRemoveAllRemovesSpecifiedElementsCaseInsensitively() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        boolean changed = set.removeAll(Arrays.asList("Y", "Z"));
        assertTrue(changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("x"));
        assertFalse(set.contains("y"));
        assertFalse(set.contains("z"));
    }

    @Test
    public void testClearEmptiesSet() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* -------------------- Iterator and Array Conversion -------------------- */

    @Test
    public void testIteratorPreservesOriginalCase() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("First");
        set.add("SECOND");
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        // Order is not guaranteed; just verify both original forms are present
        assertTrue(iterated.contains("First"));
        assertTrue(iterated.contains("SECOND"));
    }

    @Test
    public void testToArrayReturnsAllElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("one", "two"));
        Object[] arr = set.toArray();
        assertEquals(2, arr.length);
        assertTrue(Arrays.asList(arr).containsAll(Arrays.asList("one", "two")));
    }

    @Test
    public void testToArrayTypedReturnsAllElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("alpha", "beta"));
        String[] a = set.toArray(new String[0]);
        assertEquals(2, a.length);
        assertTrue(Arrays.asList(a).containsAll(Arrays.asList("alpha", "beta")));
    }

    /* -------------------- Equality and Hashing -------------------- */

    @Test
    public void testEqualsWithSameElementsDifferentCases() {
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set1.add("Dog");
        set2.add("dog");
        assertTrue(set1.equals(set2));
        assertTrue(set2.equals(set1));
    }

    @Test
    public void testEqualsWithDifferentTypesOfSet() {
        Set<String> hashSet = new HashSet<>(Arrays.asList("cat", "mouse"));
        CaseInsensitiveSet<String> ciSet = new CaseInsensitiveSet<>();
        ciSet.addAll(Arrays.asList("CAT", "MOUSE"));
        assertTrue(ciSet.equals(hashSet));
        assertTrue(hashSet.equals(ciSet));
    }

    @Test
    public void testEqualsWithNonSetObjectReturnsFalse() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("value");
        assertFalse(set.equals("not a set"));
    }

    @Test
    public void testHashCodeMatchesCaseInsensitiveSum() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("Abc", "def"));
        int expected = StringUtilities.hashCodeIgnoreCase("Abc") + StringUtilities.hashCodeIgnoreCase("def");
        assertEquals(expected, set.hashCode());
    }

    @Test
    public void testHashCodeIncludesNonStringElements() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add(10);
        set.add("Ten");
        int expected = 10 + StringUtilities.hashCodeIgnoreCase("Ten");
        assertEquals(expected, set.hashCode());
    }

    /* -------------------- Deprecated Plus/Minus Methods -------------------- */

    @Test
    @SuppressWarnings("deprecation")
    public void testMinusIterableRemovesElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        set.minus(Arrays.asList("B", "c"));
        assertEquals(1, set.size());
        assertTrue(set.contains("a"));
        assertFalse(set.contains("b"));
        assertFalse(set.contains("c"));
    }

    @Test
    @SuppressWarnings("deprecation")
    public void testMinusSingleElementRemovesIt() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("single");
        set.minus("SINGLE");
        assertTrue(set.isEmpty());
    }

    @Test
    @SuppressWarnings("deprecation")
    public void testPlusIterableAddsElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.plus(Arrays.asList("x", "Y"));
        assertEquals(2, set.size());
        assertTrue(set.contains("X"));
        assertTrue(set.contains("y"));
    }

    @Test
    @SuppressWarnings("deprecation")
    public void testPlusSingleObjectAddsIt() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.plus("Zed");
        assertTrue(set.contains("zED"));
    }

    /* -------------------- toString Representation -------------------- */

    @Test
    public void testToStringShowsOriginalCaseElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("First", "second"));
        String s = set.toString();
        // The string representation should contain the original case values
        assertTrue(s.contains("First"));
        assertTrue(s.contains("second"));
    }

    /* -------------------- Helper to Access Internal Map (Reflection) -------------------- */
    private Map<?, ?> getInternalMap(CaseInsensitiveSet<?> set) {
        try {
            java.lang.reflect.Field f = CaseInsensitiveSet.class.getDeclaredField("map");
            f.setAccessible(true);
            return (Map<?, ?>) f.get(set);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveSetTest {

    private CaseInsensitiveSet<String> set;

    @Before
    public void setUp() {
        set = new CaseInsensitiveSet<>();
    }

    /* -------------------- Constructor Tests -------------------- */

    @Test
    public void testDefaultConstructorIsEmpty() {
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testConstructorFromArrayListPreservesInsertionOrder() {
        List<String> list = new ArrayList<>(Arrays.asList("first", "Second", "third"));
        CaseInsensitiveSet<String> fromList = new CaseInsensitiveSet<>(list);
        assertEquals(list, fromList);
    }

    @Test
    public void testConstructorFromSortedSetDeduplicatesCaseInsensitive() {
        SortedSet<String> tree = new TreeSet<>(Arrays.asList("Apple", "apple", "Banana"));
        CaseInsensitiveSet<String> fromSorted = new CaseInsensitiveSet<>(tree);
        assertEquals(2, fromSorted.size());
        assertTrue(fromSorted.contains("Apple"));
        assertTrue(fromSorted.contains("Banana"));
        // The element stored should be the first encountered ("Apple")
        Iterator<String> it = fromSorted.iterator();
        assertEquals("Apple", it.next());
        assertEquals("Banana", it.next());
    }

    @Test
    public void testConstructorFromConcurrentSkipListSet() {
        ConcurrentSkipListSet<String> conc = new ConcurrentSkipListSet<>(Arrays.asList("x", "Y", "x"));
        CaseInsensitiveSet<String> fromConc = new CaseInsensitiveSet<>(conc);
        assertEquals(2, fromConc.size());
        assertTrue(fromConc.containsAll(Arrays.asList("x", "Y")));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNegativeInitialCapacity() {
        new CaseInsensitiveSet<>(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNegativeInitialCapacityAndLoadFactor() {
        new CaseInsensitiveSet<>(10, -0.5f);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorFromNullCollectionThrowsNPE() {
        new CaseInsensitiveSet<>(null);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullBackingMapThrowsNPE() {
        List<String> source = Arrays.asList("a");
        new CaseInsensitiveSet<>(source, null);
    }

    @Test
    public void testConstructorWithCustomBackingMap() {
        Map<String, Object> backing = new LinkedHashMap<>();
        List<String> source = Arrays.asList("one", "Two");
        CaseInsensitiveSet<String> custom = new CaseInsensitiveSet<>(source, backing);
        assertEquals(2, custom.size());
        assertTrue(custom.contains("ONE"));
        assertTrue(custom.contains("two"));
        // Verify that the backing map is indeed the one we passed
        assertSame(backing, getInternalMap(custom));
    }

    /* -------------------- Basic Operations -------------------- */

    @Test
    public void testAddAndContainsCaseInsensitive() {
        assertTrue(set.add("Hello"));
        assertFalse(set.add("hello")); // duplicate, case‑insensitive
        assertEquals(1, set.size());
        assertTrue(set.contains("HELLO"));
        assertTrue(set.contains("hello"));
    }

    @Test
    public void testAddMixedTypes() {
        CaseInsensitiveSet<Object> mixed = new CaseInsensitiveSet<>();
        assertTrue(mixed.add("Apple"));
        assertTrue(mixed.add(123));
        assertFalse(mixed.add("apple")); // duplicate string
        assertTrue(mixed.contains("APPLE"));
        assertTrue(mixed.contains(123));
        assertEquals(2, mixed.size());
    }

    @Test
    public void testRemoveCaseInsensitive() {
        set.add("Test");
        assertTrue(set.remove("test"));
        assertFalse(set.remove("TEST")); // already removed
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRemoveMixedTypes() {
        CaseInsensitiveSet<Object> mixed = new CaseInsensitiveSet<>();
        mixed.add("Item");
        mixed.add(456);
        assertTrue(mixed.remove("item"));
        assertFalse(mixed.remove(456)); // still present
        assertTrue(mixed.remove(456));
        assertTrue(mixed.isEmpty());
    }

    @Test
    public void testClearEmptiesSet() {
        set.addAll(Arrays.asList("a", "b", "c"));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* -------------------- Bulk Operations -------------------- */

    @Test
    public void testAddAllReturnsTrueWhenModified() {
        List<String> list = Arrays.asList("one", "two");
        assertTrue(set.addAll(list));
        assertFalse(set.addAll(list)); // no new elements
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllWithNullCollectionThrowsNPE() {
        set.addAll(null);
    }

    @Test
    public void testContainsAllCaseInsensitive() {
        set.addAll(Arrays.asList("alpha", "BETA"));
        assertTrue(set.containsAll(Arrays.asList("ALPHA", "beta")));
        assertFalse(set.containsAll(Arrays.asList("alpha", "gamma")));
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElements() {
        set.addAll(Arrays.asList("a", "b", "c"));
        boolean changed = set.retainAll(Arrays.asList("B", "D"));
        assertTrue(changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("b"));
        assertFalse(set.contains("a"));
        assertFalse(set.contains("c"));
    }

    @Test
    public void testRetainAllNoChangeWhenAllPresent() {
        set.addAll(Arrays.asList("x", "y"));
        boolean changed = set.retainAll(Arrays.asList("X", "Y"));
        assertFalse(changed);
        assertEquals(2, set.size());
    }

    @Test
    public void testRemoveAllCaseInsensitive() {
        set.addAll(Arrays.asList("dog", "cat", "mouse"));
        boolean changed = set.removeAll(Arrays.asList("CAT", "elephant"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertFalse(set.contains("cat"));
        assertTrue(set.containsAll(Arrays.asList("dog", "mouse")));
    }

    @Test
    public void testRemoveAllNoChangeWhenNothingMatches() {
        set.addAll(Arrays.asList("one"));
        boolean changed = set.removeAll(Arrays.asList("two"));
        assertFalse(changed);
        assertEquals(1, set.size());
    }

    /* -------------------- Collection Views -------------------- */

    @Test
    public void testIteratorOrderAndRemove() {
        set.addAll(Arrays.asList("first", "second", "third"));
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("first", it.next());
        it.remove(); // remove "first"
        assertFalse(set.contains("first"));
        assertEquals(2, set.size());
    }

    @Test
    public void testToArrayReturnsCorrectElementsInOrder() {
        set.addAll(Arrays.asList("A", "B", "C"));
        Object[] array = set.toArray();
        assertArrayEquals(new Object[]{"A", "B", "C"}, array);
    }

    @Test
    public void testToArrayTypedArray() {
        set.addAll(Arrays.asList("X", "Y"));
        String[] a = new String[0];
        String[] result = set.toArray(a);
        assertArrayEquals(new String[]{"X", "Y"}, result);
        // When the supplied array is large enough, it should be reused
        String[] big = new String[5];
        String[] reused = set.toArray(big);
        assertSame(big, reused);
        assertEquals(2, reused.length); // the rest of the array is null per JDK contract
        assertNull(reused[2]);
    }

    @Test(expected = NullPointerException.class)
    public void testToArrayTypedArrayWithNullThrowsNPE() {
        set.toArray((String[]) null);
    }

    @Test(expected = ArrayStoreException.class)
    public void testToArrayTypedArrayWithIncompatibleTypeThrowsException() {
        set.add("string");
        Object[] objArray = set.toArray(new Integer[0]);
    }

    /* -------------------- Equality & Hashing -------------------- */

    @Test
    public void testEqualsAndHashCodeWithCaseInsensitiveContent() {
        CaseInsensitiveSet<String> s1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> s2 = new CaseInsensitiveSet<>();
        s1.addAll(Arrays.asList("One", "Two"));
        s2.addAll(Arrays.asList("ONE", "two"));
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void testEqualsWithDifferentTypesAndSizes() {
        CaseInsensitiveSet<String> s1 = new CaseInsensitiveSet<>();
        s1.add("a");
        Set<String> other = new HashSet<>(Arrays.asList("a", "b"));
        assertFalse(s1.equals(other));
    }

    @Test
    public void testToStringPreservesOriginalCaseAndOrder() {
        set.addAll(Arrays.asList("First", "second", "THIRD"));
        assertEquals("[First, second, THIRD]", set.toString());
    }

    /* -------------------- Deprecated Methods -------------------- */

    @Test
    public void testDeprecatedPlusAddsElements() {
        set.plus("alpha");
        set.plus(Arrays.asList("beta", "Gamma"));
        assertTrue(set.containsAll(Arrays.asList("ALPHA", "BETA", "gamma")));
        assertEquals(3, set.size());
    }

    @Test
    public void testDeprecatedMinusRemovesElements() {
        set.addAll(Arrays.asList("one", "two", "three"));
        set.minus("ONE");
        set.minus(Arrays.asList("TWO", "FOUR"));
        assertFalse(set.contains("one"));
        assertFalse(set.contains("two"));
        assertTrue(set.contains("three"));
        assertEquals(1, set.size());
    }

    /* -------------------- Helper for Reflection Access -------------------- */

    /**
     * Retrieves the internal backing map via reflection.
     * Used only in the test that verifies a custom backing map is used.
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

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CaseInsensitiveSetTest {

    /* ---------- Constructor Tests ---------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testCollectionConstructorCopiesElementsCaseInsensitively() {
        List<String> list = Arrays.asList("Apple", "apple", "Banana");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(list);
        assertEquals(2, set.size());
        assertTrue(set.contains("APPLE"));
        assertTrue(set.contains("banana"));
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorNullArgument() {
        new CaseInsensitiveSet<>(null);
    }

    @Test
    public void testCollectionAndBackingMapConstructorUsesProvidedMap() {
        Map<String, Object> backing = new HashMap<>();
        List<String> src = Arrays.asList("One", "Two");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(src, backing);
        assertEquals(2, set.size());
        assertTrue(backing.containsKey("One"));
        assertTrue(backing.containsKey("Two"));
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionAndBackingMapConstructorNullCollection() {
        new CaseInsensitiveSet<>(null, new HashMap<>());
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionAndBackingMapConstructorNullMap() {
        new CaseInsensitiveSet<>(Collections.emptyList(), null);
    }

    @Test
    public void testInitialCapacityConstructorCreatesEmptySet() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>(10);
        assertTrue(set.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInitialCapacityConstructorNegative() {
        new CaseInsensitiveSet<>(-5);
    }

    @Test
    public void testInitialCapacityAndLoadFactorConstructorCreatesEmptySet() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>(10, 0.75f);
        assertTrue(set.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInitialCapacityAndLoadFactorConstructorNegativeCapacity() {
        new CaseInsensitiveSet<>(-1, 0.75f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInitialCapacityAndLoadFactorConstructorNonPositiveLoadFactor() {
        new CaseInsensitiveSet<>(10, 0f);
    }

    /* ---------- Basic Set Operations ---------- */

    @Test
    public void testAddAndContainsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertFalse(set.add("HELLO")); // duplicate, should not add
        assertTrue(set.contains("hello"));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddNonStringElements() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        assertTrue(set.add(42));
        assertTrue(set.add("Foo"));
        assertTrue(set.contains(42));
        assertTrue(set.contains("foo"));
        assertEquals(2, set.size());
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
    public void testRemoveNonExistingElement() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("A");
        assertFalse(set.remove("B"));
        assertEquals(1, set.size());
    }

    @Test
    public void testClearEmptiesSet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("x");
        set.add("y");
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* ---------- Collection Operations ---------- */

    @Test
    public void testAddAllWithDuplicatesAndCaseVariations() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> list = Arrays.asList("One", "ONE", "Two");
        assertTrue(set.addAll(list));
        assertEquals(2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllNullCollection() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(null);
    }

    @Test
    public void testContainsAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("alpha", "beta"));
        assertTrue(set.containsAll(Arrays.asList("ALPHA", "Beta")));
        assertFalse(set.containsAll(Arrays.asList("alpha", "gamma")));
    }

    @Test(expected = NullPointerException.class)
    public void testContainsAllNullArgument() {
        new CaseInsensitiveSet<>().containsAll(null);
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("A", "B", "C"));
        boolean changed = set.retainAll(Arrays.asList("b", "c"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("b"));
        assertTrue(set.contains("c"));
        assertFalse(set.contains("a"));
    }

    @Test
    public void testRetainAllNoChange() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("x", "y"));
        boolean changed = set.retainAll(Arrays.asList("X", "Y"));
        assertFalse(changed);
    }

    @Test(expected = NullPointerException.class)
    public void testRetainAllNullArgument() {
        new CaseInsensitiveSet<>().retainAll(null);
    }

    @Test
    public void testRemoveAllRemovesSpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("red", "green", "blue"));
        boolean changed = set.removeAll(Arrays.asList("GREEN", "yellow"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertFalse(set.contains("green"));
    }

    @Test
    public void testRemoveAllNoChange() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b"));
        boolean changed = set.removeAll(Arrays.asList("c"));
        assertFalse(changed);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveAllNullArgument() {
        new CaseInsensitiveSet<>().removeAll(null);
    }

    /* ---------- Array Conversion ---------- */

    @Test
    public void testToArrayReturnsAllElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("one", "two"));
        Object[] arr = set.toArray();
        assertEquals(2, arr.length);
        assertThat(Arrays.asList(arr), containsInAnyOrder("one", "two"));
    }

    @Test
    public void testToArrayWithTypedArrayFits() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b"));
        String[] a = new String[0];
        String[] result = set.toArray(a);
        assertEquals(2, result.length);
        assertThat(Arrays.asList(result), containsInAnyOrder("a", "b"));
    }

    @Test
    public void testToArrayWithLargerTypedArrayUsesProvidedArray() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("x"));
        String[] a = new String[5];
        String[] result = set.toArray(a);
        assertSame(a, result);
        assertEquals("x", result[0]);
        assertNull(result[1]); // remaining slots should be null per Collection contract
    }

    @Test(expected = NullPointerException.class)
    public void testToArrayTypedNullArray() {
        new CaseInsensitiveSet<>().toArray((String[]) null);
    }

    @Test(expected = ArrayStoreException.class)
    public void testToArrayTypedArrayWrongComponentType() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("test");
        Integer[] wrong = new Integer[0];
        set.toArray(wrong);
    }

    /* ---------- Iterator and String Representation ---------- */

    @Test
    public void testIteratorPreservesInsertionOrderAndOriginalCase() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("First");
        set.add("second");
        set.add("THIRD");
        Iterator<String> it = set.iterator();
        assertEquals("First", it.next());
        assertEquals("second", it.next());
        assertEquals("THIRD", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testToStringMatchesKeySetToString() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("A", "b"));
        assertEquals(set.map.keySet().toString(), set.toString());
    }

    /* ---------- Equality and HashCode ---------- */

    @Test
    public void testEqualsSameInstance() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.equals(set));
    }

    @Test
    public void testEqualsDifferentSetSameElementsCaseInsensitive() {
        CaseInsensitiveSet<String> s1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> s2 = new CaseInsensitiveSet<>();
        s1.addAll(Arrays.asList("One", "Two"));
        s2.addAll(Arrays.asList("ONE", "two"));
        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1));
    }

    @Test
    public void testEqualsDifferentTypes() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertFalse(set.equals("not a set"));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        CaseInsensitiveSet<String> s1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> s2 = new CaseInsensitiveSet<>();
        s1.addAll(Arrays.asList("A", "B"));
        s2.addAll(Arrays.asList("a", "b"));
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    /* ---------- Deprecated Plus/Minus Methods ---------- */

    @Test
    public void testDeprecatedPlusWithIterable() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> extra = Arrays.asList("x", "Y");
        set.plus(extra);
        assertTrue(set.contains("X"));
        assertTrue(set.contains("y"));
    }

    @Test
    public void testDeprecatedPlusWithObject() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.plus("Z");
        assertTrue(set.contains("z"));
    }

    @Test
    public void testDeprecatedMinusWithIterable() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        set.minus(Arrays.asList("B", "d"));
        assertFalse(set.contains("b"));
        assertTrue(set.contains("a"));
        assertTrue(set.contains("c"));
    }

    @Test
    public void testDeprecatedMinusWithObject() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("foo"));
        set.minus("FOO");
        assertFalse(set.contains("foo"));
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactLinkedSet}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction (empty and from a collection)</li>
 *   <li>Case‑insensitive behavior for {@code add}, {@code contains}, {@code remove}</li>
 *   <li>All {@link Set} contract methods inherited from {@link CompactSet}</li>
 *   <li>Order preservation (LinkedSet semantics)</li>
 *   <li>Equality, hashCode and toString consistency</li>
 *   <li>Protected API exposure via reflection</li>
 * </ul>
 */
public class CompactLinkedSetTest {

    /** Helper to expose the protected {@code isCaseInsensitive()} method. */
    private static boolean isCaseInsensitive(CompactLinkedSet<?> set) throws Exception {
        Method m = CompactLinkedSet.class.getDeclaredMethod("isCaseInsensitive");
        m.setAccessible(true);
        return (boolean) m.invoke(set);
    }

    /** Helper to expose the protected {@code getNewSet()} method. */
    private static Object getNewSet(CompactLinkedSet<?> set) throws Exception {
        Method m = CompactLinkedSet.class.getDeclaredMethod("getNewSet");
        m.setAccessible(true);
        return m.invoke(set);
    }

    /** Helper to expose the protected {@code compactSize()} method (used by the ctor). */
    private static int compactSize(CompactLinkedSet<?> set) throws Exception {
        Method m = CompactSet.class.getDeclaredMethod("compactSize");
        m.setAccessible(true);
        return (int) m.invoke(set);
    }

    @Test
    public void testEmptyConstructorAndBasicProperties() throws Exception {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();

        // Verify that the set reports its compact size (must be >= 2 as per ctor contract)
        assertTrue("compactSize should be >= 2", compactSize(set) >= 2);

        // Initial state
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // isCaseInsensitive should be true (protected, accessed via reflection)
        assertTrue(isCaseInsensitive(set));

        // getNewSet should return null (protected)
        assertNull(getNewSet(set));
    }

    @Test
    public void testAddAndContainsCaseInsensitive() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();

        // Add a value in lower case
        assertTrue("First add should succeed", set.add("hello"));
        assertEquals(1, set.size());

        // Adding same value with different case must be rejected
        assertFalse("Duplicate add (different case) must be rejected", set.add("HeLLo"));
        assertEquals(1, set.size());

        // contains should be case‑insensitive
        assertTrue(set.contains("HELLO"));
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("HeLLo"));

        // remove should be case‑insensitive
        assertTrue(set.remove("hElLo"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testConstructorFromCollectionPreservesCaseInsensitivity() {
        List<String> source = Arrays.asList("One", "TWO", "three", "Two", "ONE");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);

        // Duplicates differing only by case must be collapsed
        assertEquals(3, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
        assertTrue(set.contains("THREE"));
    }

    @Test
    public void testAddAllAndRetainAll() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));

        // addAll with duplicates and case variations
        assertTrue(set.addAll(Arrays.asList("B", "d", "E", "a")));
        // Expected elements: a,b,c,d,e (case‑insensitive)
        assertEquals(5, set.size());
        assertTrue(set.containsAll(Arrays.asList("A", "b", "C", "d", "e")));

        // retainAll keeping only a subset (case‑insensitive)
        assertTrue(set.retainAll(Arrays.asList("A", "E", "x")));
        assertEquals(2, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("e"));
        assertFalse(set.contains("b"));
    }

    @Test
    public void testRemoveAllAndClear() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("alpha", "beta", "gamma", "delta"));

        // removeAll with mixed case
        assertTrue(set.removeAll(Arrays.asList("BETA", "Gamma")));
        assertEquals(2, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("delta"));
        assertFalse(set.contains("beta"));
        assertFalse(set.contains("gamma"));

        // clear empties the set
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testIteratorOrderPreservesInsertion() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        List<String> insertionOrder = Arrays.asList("first", "second", "third");
        set.addAll(insertionOrder);

        Iterator<String> it = set.iterator();
        for (String expected : insertionOrder) {
            assertTrue(it.hasNext());
            assertEquals(expected, it.next());
        }
        assertFalse(it.hasNext());
    }

    @Test
    public void testToArrayMethods() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList(1, 2, 3));

        // Object[] version
        Object[] objArray = set.toArray();
        assertArrayEquals(new Object[]{1, 2, 3}, objArray);

        // Generic T[] version
        Integer[] intArray = set.toArray(new Integer[0]);
        assertArrayEquals(new Integer[]{1, 2, 3}, intArray);
    }

    @Test
    public void testEqualsHashCodeAndToString() {
        CompactLinkedSet<String> set1 = new CompactLinkedSet<>();
        CompactLinkedSet<String> set2 = new CompactLinkedSet<>();

        set1.addAll(Arrays.asList("x", "Y", "z"));
        set2.addAll(Arrays.asList("Z", "y", "X")); // different order, different case

        // Equality must be true (case‑insensitive, order‑independent per Set contract)
        assertEquals(set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());

        // toString should contain all elements (order may reflect insertion)
        String s = set1.toString();
        assertThat(s, allOf(containsString("x"), containsString("Y"), containsString("z")));
    }

    @Test
    public void testContainsAllAndIsEmptyBehavior() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.isEmpty());

        set.addAll(Arrays.asList("one", "two"));
        assertFalse(set.isEmpty());

        // containsAll should be case‑insensitive
        assertTrue(set.containsAll(Arrays.asList("ONE", "Two")));
        assertFalse(set.containsAll(Arrays.asList("ONE", "Three")));
    }

    @Test
    public void testNullHandling() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();

        // Adding null should be allowed (standard Set behavior) and counted as a distinct element
        assertTrue(set.add(null));
        assertEquals(1, set.size());
        assertTrue(set.contains(null));

        // Adding another null must be rejected (duplicate)
        assertFalse(set.add(null));
        assertEquals(1, set.size());

        // remove null
        assertTrue(set.remove(null));
        assertTrue(set.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrows() {
        new CompactLinkedSet<String>((Collection<String>) null);
    }

    @Test
    public void testAddReturnsBooleanAccordingToSetContract() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();

        // First addition returns true
        assertTrue(set.add("item"));
        // Adding duplicate (case‑insensitive) returns false
        assertFalse(set.add("ITEM"));
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class CompactCIHashSetTest {

    /*** Helper to create a set with initial elements ***/
    private CompactCIHashSet<String> newSet(String... elements) {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        Collections.addAll(set, elements);
        return set;
    }

    @Test
    public void testDefaultConstructorIsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // add with one case
        assertTrue(set.add("Apple"));
        // contains should be true regardless of case
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("APPLE"));
        // adding the same value with a different case must not increase size
        assertFalse(set.add("aPPLe"));
        assertEquals(1, set.size());

        // removal should also be case‑insensitive
        assertTrue(set.remove("ApPlE"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testCollectionConstructorCopiesElementsCaseInsensitively() {
        List<String> source = Arrays.asList("One", "Two", "ONE", "three");
        CompactCIHashSet<String> set = new CompactCIHashSet<>(source);

        // "One" and "ONE" collapse into a single entry
        assertEquals(3, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("TWO"));
        assertTrue(set.contains("THREE"));
    }

    @Test
    public void testAddAllHandlesDuplicatesCaseInsensitively() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        List<String> toAdd = Arrays.asList("Alpha", "BETA", "alpha", "beta", "Gamma");
        assertTrue(set.addAll(toAdd));

        // "Alpha"/"alpha" and "BETA"/"beta" collapse
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("ALPHA", "beta", "GAMMA")));
    }

    @Test
    public void testRemoveAllCaseInsensitive() {
        CompactCIHashSet<String> set = newSet("cat", "Dog", "ELEPHANT");
        List<String> toRemove = Arrays.asList("CAT", "dog");
        assertTrue(set.removeAll(toRemove));

        // Only "ELEPHANT" should remain
        assertEquals(1, set.size());
        assertTrue(set.contains("elephant"));
    }

    @Test
    public void testRetainAllKeepsOnlyMatchingElementsCaseInsensitive() {
        CompactCIHashSet<String> set = newSet("Red", "Green", "Blue");
        List<String> toRetain = Arrays.asList("green", "YELLOW");
        assertTrue(set.retainAll(toRetain));

        // Only "Green" (case‑insensitive) should stay
        assertEquals(1, set.size());
        assertTrue(set.contains("GREEN"));
    }

    @Test
    public void testClearEmptiesSet() {
        CompactCIHashSet<String> set = newSet("a", "b", "c");
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testIteratorTraversesAllElements() {
        CompactCIHashSet<String> set = newSet("x", "Y", "z");
        Set<String> iterated = new HashSet<>();
        for (String s : set) {
            iterated.add(s);
        }
        // iterator should have visited exactly the same logical elements (case‑insensitive)
        assertThat(iterated, containsInAnyOrder("x", "Y", "z"));
    }

    @Test
    public void testToArrayReturnsAllElements() {
        CompactCIHashSet<String> set = newSet("one", "two", "three");
        Object[] array = set.toArray();
        assertEquals(3, array.length);
        assertThat(Arrays.asList(array), containsInAnyOrder("one", "two", "three"));
    }

    @Test
    public void testToTypedArray() {
        CompactCIHashSet<String> set = newSet("alpha", "beta");
        String[] typed = set.toArray(new String[0]);
        assertEquals(2, typed.length);
        assertThat(Arrays.asList(typed), containsInAnyOrder("alpha", "beta"));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactCIHashSet<String> set1 = newSet("A", "b", "C");
        CompactCIHashSet<String> set2 = newSet("a", "B", "c");
        CompactCIHashSet<String> set3 = newSet("a", "b"); // different size

        // Equality should be true for case‑insensitive equivalent sets
        assertTrue(set1.equals(set2));
        assertTrue(set2.equals(set1));
        assertEquals(set1.hashCode(), set2.hashCode());

        // Different content => not equal
        assertFalse(set1.equals(set3));
        assertFalse(set3.equals(set1));
    }

    @Test
    public void testToStringContainsElements() {
        CompactCIHashSet<String> set = newSet("foo", "bar");
        String s = set.toString();
        // The exact format is not mandated, but it must contain the elements
        assertThat(s, allOf(containsString("foo"), containsString("bar")));
    }

    @Test
    public void testIsCaseInsensitiveOverride() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        // The protected method is exposed via reflection for testing
        try {
            java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
            m.setAccessible(true);
            assertTrue((Boolean) m.invoke(set));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testDeprecatedGetNewSetReturnsNull() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        try {
            java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("getNewSet");
            m.setAccessible(true);
            assertNull(m.invoke(set));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testContainsAllWithMixedCase() {
        CompactCIHashSet<String> set = newSet("one", "two", "three");
        List<String> query = Arrays.asList("ONE", "Two");
        assertTrue(set.containsAll(query));

        List<String> notAll = Arrays.asList("ONE", "four");
        assertFalse(set.containsAll(notAll));
    }

    @Test
    public void testAddNullElementIfSupported() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        // Behaviour for null is not defined in the source; we simply verify that the call does not throw
        try {
            boolean added = set.add(null);
            // If null is accepted, size should be 1 and contains(null) true
            if (added) {
                assertEquals(1, set.size());
                assertTrue(set.contains(null));
            } else {
                // If not added, size stays 0 and contains(null) false
                assertEquals(0, set.size());
                assertFalse(set.contains(null));
            }
        } catch (NullPointerException npe) {
            // Some implementations may reject null – treat as acceptable outcome
        }
    }
}

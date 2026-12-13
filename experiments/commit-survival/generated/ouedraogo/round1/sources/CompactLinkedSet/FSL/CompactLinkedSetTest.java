package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.*;

public class CompactLinkedSetTest {

    /** Helper subclass to expose protected members for testing. */
    private static class TestableCompactLinkedSet<E> extends CompactLinkedSet<E> {
        TestableCompactLinkedSet() { super(); }
        TestableCompactLinkedSet(Collection<E> other) { super(other); }

        /** Expose the protected compactSize() method. */
        int getCompactSize() {
            try {
                Method m = CompactSet.class.getDeclaredMethod("compactSize");
                m.setAccessible(true);
                return (int) m.invoke(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Expose the protected getNewSet() method. */
        Set<E> invokeGetNewSet() {
            try {
                Method m = CompactSet.class.getDeclaredMethod("getNewSet");
                m.setAccessible(true);
                @SuppressWarnings("unchecked")
                Set<E> s = (Set<E>) m.invoke(this);
                return s;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testEmptyConstructor() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size of new set should be 0", 0, set.size());
    }

    @Test
    public void testConstructorFromCollection() {
        List<String> list = Arrays.asList("alpha", "beta", "gamma");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(list);
        assertEquals("Set should contain all elements from collection", 3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));
    }

    @Test
    public void testAddContainsAndSize() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        assertTrue(set.add(1));
        assertTrue(set.add(2));
        assertTrue(set.add(3));

        assertEquals(3, set.size());
        assertTrue(set.contains(1));
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));
    }

    @Test
    public void testAddDuplicateReturnsFalse() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("dup"));
        assertFalse("Adding duplicate should return false", set.add("dup"));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveExistingAndNonExisting() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("a");
        set.add("b");

        assertTrue("Remove existing element should return true", set.remove("a"));
        assertFalse("Set should no longer contain removed element", set.contains("a"));
        assertEquals(1, set.size());

        assertFalse("Removing non‑existing element should return false", set.remove("c"));
        assertEquals(1, set.size());
    }

    @Test
    public void testClearEmptiesSet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("x");
        set.add("y");
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testNullElementHandling() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testIterationOrderBeforeTransition() throws Exception {
        TestableCompactLinkedSet<Integer> set = new TestableCompactLinkedSet<>();
        int compactSize = set.getCompactSize();

        // Add exactly compactSize elements (no transition yet)
        for (int i = 0; i < compactSize; i++) {
            set.add(i);
        }

        // Verify iteration order matches insertion order
        List<Integer> iterated = new ArrayList<>();
        for (Integer v : set) {
            iterated.add(v);
        }
        List<Integer> expected = new ArrayList<>();
        for (int i = 0; i < compactSize; i++) {
            expected.add(i);
        }
        assertEquals("Iteration order before transition should follow insertion order", expected, iterated);
    }

    @Test
    public void testIterationOrderAfterTransitionToLinkedHashSet() throws Exception {
        TestableCompactLinkedSet<String> set = new TestableCompactLinkedSet<>();
        int compactSize = set.getCompactSize();

        // Fill up to compactSize elements
        for (int i = 0; i < compactSize; i++) {
            set.add("e" + i);
        }

        // Add one more element to trigger transition (> compactSize)
        set.add("trigger");

        // Verify that the internal delegate is a LinkedHashSet by checking order preservation
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }

        List<String> expected = new ArrayList<>();
        for (int i = 0; i < compactSize; i++) {
            expected.add("e" + i);
        }
        expected.add("trigger");

        assertEquals("Iteration order after transition should preserve insertion order", expected, iterated);
    }

    @Test
    public void testTransitionUsesLinkedHashSet() throws Exception {
        TestableCompactLinkedSet<Integer> set = new TestableCompactLinkedSet<>();
        int compactSize = set.getCompactSize();

        // Force transition by exceeding compactSize
        for (int i = 0; i <= compactSize; i++) { // <= triggers > compactSize
            set.add(i);
        }

        // Use reflection to obtain the private delegate field from CompactSet (named 'set')
        Field delegateField = CompactSet.class.getDeclaredField("set");
        delegateField.setAccessible(true);
        Object delegate = delegateField.get(set);

        assertTrue("After transition the delegate should be a LinkedHashSet",
                delegate instanceof LinkedHashSet);
    }

    @Test
    public void testAddManyElementsBeyondCompactSize() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        // Add 100 distinct elements – far beyond any reasonable compactSize
        for (int i = 0; i < 100; i++) {
            assertTrue(set.add(i));
        }
        assertEquals(100, set.size());

        // Verify that all elements are present
        for (int i = 0; i < 100; i++) {
            assertTrue(set.contains(i));
        }
    }

    @Test
    public void testConstructorFromCollectionWithDuplicates() {
        List<String> list = Arrays.asList("a", "b", "a", "c", "b");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(list);
        // Duplicates must be eliminated
        assertEquals(3, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains("c"));
    }

    @Test
    public void testProtectedGetNewSetReturnsLinkedHashSet() throws Exception {
        TestableCompactLinkedSet<String> set = new TestableCompactLinkedSet<>();
        Set<String> newSet = set.invokeGetNewSet();
        assertTrue("getNewSet should return a LinkedHashSet", newSet instanceof LinkedHashSet);
    }
}

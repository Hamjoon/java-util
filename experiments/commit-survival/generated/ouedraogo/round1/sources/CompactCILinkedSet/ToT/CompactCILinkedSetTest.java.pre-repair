package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactCILinkedSetTest {

    /** Helper to invoke the protected compactSize() method via reflection. */
    private int getCompactSize(CompactCILinkedSet<?> set) {
        try {
            java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("compactSize");
            m.setAccessible(true);
            return (int) m.invoke(set);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Helper to invoke the protected isCaseInsensitive() method via reflection. */
    private boolean isCaseInsensitive(CompactCILinkedSet<?> set) {
        try {
            java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
            m.setAccessible(true);
            return (boolean) m.invoke(set);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Helper to invoke the protected getNewSet() method via reflection. */
    @SuppressWarnings("unchecked")
    private Set<?> getNewSet(CompactCILinkedSet<?> set) {
        try {
            java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("getNewSet");
            m.setAccessible(true);
            return (Set<?>) m.invoke(set);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Test the no‑arg constructor creates an empty set. */
    @Test
    public void testEmptyConstructor() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
    }

    /** Test the collection‑based constructor copies elements correctly and respects case‑insensitivity. */
    @Test
    public void testCollectionConstructor() {
        List<String> list = Arrays.asList("One", "Two", "one"); // "One" and "one" are duplicates case‑insensitively
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(list);
        assertEquals("Duplicate (case‑insensitive) should be collapsed", 2, set.size());
        assertTrue(set.contains("ONE"));
        assertTrue(set.contains("two"));
    }

    /** Verify that add() works, size updates, and case‑insensitive duplicates are ignored. */
    @Test
    public void testAddAndCaseInsensitiveBehavior() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue(set.add("Alpha"));
        assertTrue(set.add("Beta"));
        assertFalse("Adding duplicate differing only by case should return false", set.add("alpha"));
        assertEquals(2, set.size());
        assertTrue(set.contains("ALPHA"));
        assertTrue(set.contains("beta"));
    }

    /** Ensure iterator returns elements in insertion order (linked behavior). */
    @Test
    public void testIterationOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("first");
        set.add("second");
        set.add("third");
        Iterator<String> it = set.iterator();
        assertThat(it.next(), is("first"));
        assertThat(it.next(), is("second"));
        assertThat(it.next(), is("third"));
        assertFalse(it.hasNext());
    }

    /** Verify that after exceeding compactSize() the internal delegate switches to a CaseInsensitiveSet (linked). */
    @Test
    public void testTransitionToLinkedSet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        int compact = getCompactSize(set);
        // Fill the set up to the compact threshold
        for (int i = 0; i < compact; i++) {
            assertTrue(set.add("item" + i));
        }
        assertEquals(compact, set.size());

        // The internal set should still be the compact representation; we cannot see it directly,
        // but we can check that adding one more element does not break ordering or case‑insensitivity.
        assertTrue(set.add("extra"));
        assertEquals(compact + 1, set.size());

        // Verify order is still insertion order after transition
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < compact; i++) expected.add("item" + i);
        expected.add("extra");
        assertThat(new ArrayList<>(set), is(expected));
    }

    /** Test remove() works for existing and non‑existing elements, respecting case‑insensitivity. */
    @Test
    public void testRemove() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("RemoveMe");
        set.add("Stay");
        assertTrue(set.remove("removeme")); // case‑insensitive removal
        assertFalse(set.contains("RemoveMe"));
        assertEquals(1, set.size());
        assertFalse("Removing non‑existent element should return false", set.remove("unknown"));
    }

    /** Ensure clear() empties the set completely. */
    @Test
    public void testClear() {
        CompactCILinkedSet<Integer> set = new CompactCILinkedSet<>();
        set.add(1);
        set.add(2);
        set.add(3);
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /** Verify the protected isCaseInsensitive() returns true (as per class contract). */
    @Test
    public void testIsCaseInsensitiveFlag() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("CompactCILinkedSet must be case‑insensitive", isCaseInsensitive(set));
    }

    /** Directly invoke the protected getNewSet() to confirm it creates a CaseInsensitiveSet with expected capacity. */
    @Test
    public void testGetNewSetCreatesCaseInsensitiveSet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        Set<?> newSet = getNewSet(set);
        assertThat(newSet, instanceOf(CaseInsensitiveSet.class));
        // The capacity should be compactSize() + 1; we can only test that it's at least that size.
        int expectedCapacity = getCompactSize(set) + 1;
        // Since CaseInsensitiveSet does not expose capacity, we verify that we can add that many distinct elements.
        for (int i = 0; i < expectedCapacity; i++) {
            assertTrue(newSet.add("key" + i));
        }
        assertEquals(expectedCapacity, newSet.size());
    }
}

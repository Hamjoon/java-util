package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactLinkedSetTest {

    /*** Basic construction and empty‑set behavior ***/
    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
        assertFalse("Contains any element should be false", set.contains("anything"));
    }

    /*** Constructor that accepts a collection – normal case ***/
    @Test
    public void testCollectionConstructorCopiesElements() {
        List<String> source = Arrays.asList("Apple", "Banana", "Cherry");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);
        assertEquals("Size should match source size", source.size(), set.size());
        for (String s : source) {
            assertTrue("Set should contain " + s, set.contains(s));
        }
    }

    /*** Constructor that accepts a collection – null argument ***/
    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorNullThrows() {
        new CompactLinkedSet<String>(null);
    }

    /*** Adding elements and case‑insensitivity ***/
    @Test
    public void testAddAndCaseInsensitiveContains() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("Adding first element should return true", set.add("Apple"));
        assertTrue("Set should contain element with same case", set.contains("Apple"));
        assertTrue("Set should contain element regardless of case", set.contains("apple"));
        assertFalse("Adding duplicate with different case should return false", set.add("apple"));
        assertEquals("Size should be 1 after duplicate add", 1, set.size());
    }

    /*** Remove with different case ***/
    @Test
    public void testRemoveCaseInsensitive() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("Banana");
        assertTrue("Remove using different case should succeed", set.remove("BANANA"));
        assertFalse("Set should be empty after removal", set.contains("banana"));
        assertEquals("Size should be 0 after removal", 0, set.size());
    }

    /*** Insertion order is preserved ***/
    @Test
    public void testIteratorPreservesInsertionOrder() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("first");
        set.add("second");
        set.add("third");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext());
    }

    /*** addAll works and respects case‑insensitivity ***/
    @Test
    public void testAddAllWithDuplicatesAndCase() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("One");
        List<String> toAdd = Arrays.asList("Two", "ONE", "three");
        assertTrue("addAll should report change", set.addAll(toAdd));
        assertEquals("Size should be 3 (ONE is duplicate of One)", 3, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("TWO"));
        assertTrue(set.contains("Three"));
    }

    /*** retainAll keeps only specified elements (case‑insensitive) ***/
    @Test
    public void testRetainAllCaseInsensitive() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("Alpha", "Beta", "Gamma"));
        Collection<String> retain = Arrays.asList("beta", "DELTA");
        assertTrue(set.retainAll(retain));
        assertEquals(1, set.size());
        assertTrue(set.contains("beta"));
        assertFalse(set.contains("Alpha"));
    }

    /*** removeAll removes matching elements (case‑insensitive) ***/
    @Test
    public void testRemoveAllCaseInsensitive() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("Red", "Green", "Blue"));
        Collection<String> toRemove = Arrays.asList("GREEN", "yellow");
        assertTrue(set.removeAll(toRemove));
        assertEquals(2, set.size());
        assertFalse(set.contains("green"));
        assertTrue(set.contains("Red"));
        assertTrue(set.contains("Blue"));
    }

    /*** toArray returns elements in insertion order ***/
    @Test
    public void testToArrayOrder() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"a", "b", "c"}, arr);
    }

    /*** toArray(T[]) works with exact type ***/
    @Test
    public void testTypedToArray() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("x", "y"));
        String[] arr = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"x", "y"}, arr);
    }

    /*** equals and hashCode are consistent and ignore case ***/
    @Test
    public void testEqualsAndHashCodeCaseInsensitive() {
        CompactLinkedSet<String> set1 = new CompactLinkedSet<>();
        CompactLinkedSet<String> set2 = new CompactLinkedSet<>();
        set1.addAll(Arrays.asList("One", "Two"));
        set2.addAll(Arrays.asList("one", "TWO"));
        assertEquals("Sets with same elements ignoring case should be equal", set1, set2);
        assertEquals("Hash codes must match for equal sets", set1.hashCode(), set2.hashCode());
    }

    /*** toString contains all elements ***/
    @Test
    public void testToStringContainsElements() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("cat", "dog"));
        String s = set.toString();
        // The exact format is not mandated; just verify both elements appear.
        assertTrue("toString should contain 'cat'", s.contains("cat"));
        assertTrue("toString should contain 'dog'", s.contains("dog"));
    }

    /*** clear empties the set ***/
    @Test
    public void testClearEmptiesSet() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue("After clear set should be empty", set.isEmpty());
        assertEquals(0, set.size());
    }

    /*** isCaseInsensitive returns true (protected) – accessed via subclass ***/
    @Test
    public void testIsCaseInsensitiveIsTrue() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        // Use reflection to invoke the protected method
        try {
            java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
            m.setAccessible(true);
            boolean result = (Boolean) m.invoke(set);
            assertTrue("isCaseInsensitive should return true", result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /*** getNewSet is deprecated and returns null (protected) – accessed via reflection ***/
    @Test
    public void testGetNewSetReturnsNull() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        try {
            java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("getNewSet");
            m.setAccessible(true);
            Object result = m.invoke(set);
            assertNull("Deprecated getNewSet should return null", result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }
}

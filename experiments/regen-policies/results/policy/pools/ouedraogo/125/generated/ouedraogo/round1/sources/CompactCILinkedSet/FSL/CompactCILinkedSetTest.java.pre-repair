package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import com.cedarsoftware.util.CompactSet;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CompactCILinkedSetTest {

    /*** Constructor tests ***/

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("New set must be empty", set.isEmpty());
        assertEquals("Size must be 0", 0, set.size());
    }

    @Test
    public void testCollectionConstructorCopiesElements() {
        List<String> source = Arrays.asList("One", "Two", "Three");
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);
        assertEquals("All elements must be present", 3, set.size());
        for (String s : source) {
            assertTrue("Set must contain " + s, set.contains(s));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorRejectsNull() {
        new CompactCILinkedSet<String>(null);
    }

    /*** Case‑insensitivity tests ***/

    @Test
    public void testAddIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue(set.add("Apple"));
        // Adding same word with different case must not increase size and must return false
        assertFalse("Duplicate (different case) should not be added", set.add("APPLE"));
        assertEquals(1, set.size());
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("ApPlE"));
    }

    @Test
    public void testRemoveIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("Banana");
        assertTrue(set.remove("BANANA"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testContainsAllIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("Cat", "Dog"));
        List<String> query = Arrays.asList("cat", "DOG");
        assertTrue(set.containsAll(query));
    }

    /*** Insertion‑order (linked) tests ***/

    @Test
    public void testIterationPreservesInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("first");
        set.add("second");
        set.add("THIRD");
        // duplicate with different case – should be ignored
        set.add("third");

        List<String> expected = Arrays.asList("first", "second", "THIRD");
        List<String> actual = new ArrayList<>();
        for (String s : set) {
            actual.add(s);
        }
        assertEquals("Iteration order must follow insertion order", expected, actual);
    }

    /*** Bulk‑operation tests ***/

    @Test
    public void testAddAllPreservesCaseInsensitivity() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        List<String> toAdd = Arrays.asList("Alpha", "beta", "GAMMA");
        assertTrue(set.addAll(toAdd));
        // Adding again with different case must not change the set
        List<String> duplicate = Arrays.asList("ALPHA", "Beta", "gamma");
        assertFalse(set.addAll(duplicate));
        assertEquals(3, set.size());
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElementsCaseInsensitively() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));
        Collection<String> retain = Arrays.asList("one", "THREE");
        assertTrue(set.retainAll(retain));
        assertEquals(2, set.size());
        assertTrue(set.contains("One"));
        assertTrue(set.contains("Three"));
        assertFalse(set.contains("Two"));
    }

    @Test
    public void testRemoveAllRemovesElementsCaseInsensitively() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("Red", "Green", "Blue"));
        Collection<String> toRemove = Arrays.asList("GREEN", "blue");
        assertTrue(set.removeAll(toRemove));
        assertEquals(1, set.size());
        assertTrue(set.contains("Red"));
        assertFalse(set.contains("Green"));
        assertFalse(set.contains("Blue"));
    }

    /*** Miscellaneous Set contract tests ***/

    @Test
    public void testClearEmptiesSet() {
        CompactCILinkedSet<Integer> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactCILinkedSet<String> a = new CompactCILinkedSet<>();
        CompactCILinkedSet<String> b = new CompactCILinkedSet<>();

        a.addAll(Arrays.asList("X", "Y"));
        b.addAll(Arrays.asList("x", "y")); // same elements, different case → stored case differs

        // The stored elements keep their original case, therefore the two sets are NOT equal
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // After normalising case by adding same literals, they become equal
        CompactCILinkedSet<String> c = new CompactCILinkedSet<>();
        c.addAll(Arrays.asList("X", "Y"));
        assertEquals(a, c);
        assertEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void testToArrayPreservesInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        Object[] array = set.toArray();
        assertArrayEquals(new Object[]{"a", "b", "c"}, array);
    }

    @Test
    public void testToTypedArrayPreservesInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("x", "y"));
        String[] array = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"x", "y"}, array);
    }

    @Test
    public void testToStringContainsElements() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("one", "two"));
        String s = set.toString();
        assertTrue(s.contains("one"));
        assertTrue(s.contains("two"));
    }

    /*** Protected‑API visibility tests (same package) ***/

    @Test
    public void testIsCaseInsensitiveReturnsTrue() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("isCaseInsensitive must return true for CI set", set.isCaseInsensitive());
    }

    @Test
    public void testGetNewSetReturnsNull() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertNull("Deprecated getNewSet should return null", set.getNewSet());
    }

    /*** Null handling tests ***/

    @Test
    public void testAddNullAndContainsNull() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("Adding null should succeed", set.add(null));
        assertTrue("Set must contain null after addition", set.contains(null));
        // Adding null again must return false (duplicate)
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveNull() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add(null);
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
    }
}

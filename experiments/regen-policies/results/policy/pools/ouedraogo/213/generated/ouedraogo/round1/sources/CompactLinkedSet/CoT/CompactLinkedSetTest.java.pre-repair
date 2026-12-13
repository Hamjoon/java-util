package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactLinkedSetTest {

    /* -------------------------------------------------
     *  Public constructors (the only methods declared in CompactLinkedSet)
     * ------------------------------------------------- */
    // CompactLinkedSet()
    // CompactLinkedSet(Collection<E> other)

    /* -------------------------------------------------
     *  Basic constructor tests
     * ------------------------------------------------- */

    @Test
    public void testEmptyConstructorCreatesEmptySet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
    }

    @Test
    public void testConstructorWithCollectionCopiesElements() {
        List<String> source = Arrays.asList("Alpha", "Beta", "Gamma");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);
        assertEquals("Size must match source collection", source.size(), set.size());
        for (String s : source) {
            assertTrue("Set must contain element '" + s + "'", set.contains(s));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrowsNPE() {
        new CompactLinkedSet<String>(null);
    }

    /* -------------------------------------------------
     *  Case‑insensitivity behaviour (core feature)
     * ------------------------------------------------- */

    @Test
    public void testAddAndContainsAreCaseInsensitive() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("Hello"));
        assertTrue(set.contains("hello"));          // different case
        assertTrue(set.contains("HELLO"));          // upper case
        assertFalse(set.add("HELLO"));              // duplicate, should return false
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveIsCaseInsensitive() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("World");
        assertTrue(set.remove("world"));            // different case
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddAllHandlesCaseInsensitiveDuplicates() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        List<String> list = Arrays.asList("One", "two", "ONE", "Two");
        boolean changed = set.addAll(list);
        assertTrue("addAll should report change", changed);
        assertEquals("Duplicates with different case must be collapsed", 2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("TWO"));
    }

    /* -------------------------------------------------
     *  Null handling
     * ------------------------------------------------- */

    @Test
    public void testAddNullElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("First null add should succeed", set.add(null));
        assertTrue("Set should contain null after addition", set.contains(null));
        assertFalse("Second null add must be reported as duplicate", set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveNullElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add(null);
        assertTrue("Removing null should succeed", set.remove(null));
        assertFalse("Set should no longer contain null", set.contains(null));
        assertTrue(set.isEmpty());
    }

    /* -------------------------------------------------
     *  Standard Set operations
     * ------------------------------------------------- */

    @Test
    public void testClearEmptiesSet() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.add(1);
        set.add(2);
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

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

    @Test
    public void testToArrayReturnsAllElementsInOrder() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("A");
        set.add("B");
        set.add("C");

        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"A", "B", "C"}, arr);
    }

    @Test
    public void testToArrayTypedReturnsAllElementsInOrder() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("X");
        set.add("Y");

        String[] arr = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"X", "Y"}, arr);
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        CompactLinkedSet<String> set1 = new CompactLinkedSet<>();
        CompactLinkedSet<String> set2 = new CompactLinkedSet<>();

        set1.add("a");
        set1.add("b");

        set2.add("B"); // different case, should be considered equal
        set2.add("A");

        assertEquals("Sets with same elements (case‑insensitive) must be equal", set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());
    }

    @Test
    public void testWithConfigPreservesElements() {
        CompactLinkedSet<String> original = new CompactLinkedSet<>();
        original.add("alpha");
        original.add("beta");

        Map<String, Object> config = new HashMap<>();
        config.put("someKey", "someValue");

        CompactLinkedSet<String> configured = (CompactLinkedSet<String>) original.withConfig(config);
        assertThat("Configured set should not be null", configured, notNullValue());
        assertEquals("Configured set must retain original size", original.size(), configured.size());
        assertTrue(configured.contains("ALPHA"));
        assertTrue(configured.contains("BETA"));
    }

    /* -------------------------------------------------
     *  Edge cases for bulk operations
     * ------------------------------------------------- */

    @Test
    public void testRetainAllKeepsOnlySpecifiedElementsCaseInsensitive() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));

        boolean changed = set.retainAll(Arrays.asList("ONE", "three"));
        assertTrue("retainAll should report a change", changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("THREE"));
        assertFalse(set.contains("Two"));
    }

    @Test
    public void testRemoveAllRemovesCaseInsensitiveMatches() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("Red", "Green", "Blue"));

        boolean changed = set.removeAll(Arrays.asList("green", "YELLOW"));
        assertTrue("removeAll should report a change when something is removed", changed);
        assertEquals(2, set.size());
        assertFalse(set.contains("GREEN"));
        assertTrue(set.contains("Red"));
        assertTrue(set.contains("Blue"));
    }

    @Test
    public void testContainsAllIsCaseInsensitive() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("Cat", "Dog", "Fish"));

        assertTrue(set.containsAll(Arrays.asList("cat", "DOG")));
        assertFalse(set.containsAll(Arrays.asList("cat", "bird")));
    }
}

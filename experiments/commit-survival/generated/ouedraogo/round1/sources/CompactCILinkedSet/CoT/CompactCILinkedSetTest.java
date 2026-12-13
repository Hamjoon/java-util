package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class CompactCILinkedSetTest {

    /* ----------------------------------------------------------------------
     * List of public methods (including inherited ones) for CompactCILinkedSet
     * ----------------------------------------------------------------------
     * 1. CompactCILinkedSet()
     * 2. CompactCILinkedSet(Collection<E> other)
     * 3. int size()
     * 4. boolean isEmpty()
     * 5. boolean contains(Object item)
     * 6. Iterator<E> iterator()
     * 7. boolean add(E item)
     * 8. boolean remove(Object item)
     * 9. void clear()
     * ---------------------------------------------------------------------- */

    /**
     * Basic test for the no‑arg constructor.
     */
    @Test
    public void testEmptyConstructor() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertEquals("New set should be empty", 0, set.size());
        assertTrue("New set should be empty", set.isEmpty());
    }

    /**
     * Basic test for the constructor that takes a collection.
     */
    @Test
    public void testCollectionConstructor() {
        List<String> source = Arrays.asList("One", "Two", "Three");
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);
        assertEquals("Size should match source collection size", source.size(), set.size());
        for (String s : source) {
            assertTrue("Set should contain element from source collection", set.contains(s));
        }
    }

    /**
     * Verify that passing a null collection to the collection‑constructor throws NPE.
     */
    @Test(expected = NullPointerException.class)
    public void testCollectionConstructor_NullArgument() {
        new CompactCILinkedSet<String>(null);
    }

    /**
     * Test basic add / contains functionality and case‑insensitivity.
     */
    @Test
    public void testAddAndContains_CaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("First add should succeed", set.add("Hello"));
        assertEquals(1, set.size());

        // case‑insensitive lookup
        assertTrue("Contains should be case‑insensitive (lower)", set.contains("hello"));
        assertTrue("Contains should be case‑insensitive (upper)", set.contains("HELLO"));
    }

    /**
     * Adding a duplicate (ignoring case) must return false and not change size.
     */
    @Test
    public void testAddDuplicate_CaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue(set.add("Test"));
        assertFalse("Adding duplicate with different case must return false", set.add("test"));
        assertEquals("Size must stay 1 after duplicate add", 1, set.size());
    }

    /**
     * Removing an element using a different case must succeed.
     */
    @Test
    public void testRemove_CaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("RemoveMe");
        assertTrue("Remove with different case must succeed", set.remove("removeme"));
        assertEquals(0, set.size());
        assertFalse("Set should no longer contain the element", set.contains("RemoveMe"));
    }

    /**
     * Removing a non‑present element must return false and leave the set unchanged.
     */
    @Test
    public void testRemoveNonExisting() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("present");
        assertFalse("Removing non‑existing element should return false", set.remove("absent"));
        assertEquals(1, set.size());
    }

    /**
     * clear() must empty the set.
     */
    @Test
    public void testClear() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("a");
        set.add("b");
        set.add("c");
        assertFalse(set.isEmpty());

        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals(0, set.size());
    }

    /**
     * Verify that iteration order is preserved (linked behaviour) when the
     * internal delegate switches from the compact representation to the
     * linked case‑insensitive set.  The exact compactSize() is not part of the
     * public API, but the default in CompactSet is 8 (as per library source).
     * We therefore add more than 8 distinct elements.
     */
    @Test
    public void testIteratorOrderAfterTransition() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();

        // add 12 distinct strings (greater than typical compactSize of 8)
        List<String> added = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            String value = "item" + i;
            added.add(value);
            set.add(value);
        }

        // collect iteration order
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }

        assertEquals("Iterated size must match added size", added.size(), iterated.size());
        assertThat("Iteration order must be the insertion order", iterated, contains(added.toArray()));
    }

    /**
     * Adding a null element should throw NullPointerException.  The underlying
     * CaseInsensitiveSet does not accept null keys, and CompactSet follows the
     * same contract.
     */
    @Test(expected = NullPointerException.class)
    public void testAddNullThrows() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add(null);
    }

    /**
     * contains(null) should return false (or throw NPE).  The library defines
     * case‑insensitive behavior only for non‑null Strings, so we expect false.
     */
    @Test
    public void testContainsNull() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("something");
        assertFalse("contains(null) should be false", set.contains(null));
    }

    /**
     * Verify that the protected method isCaseInsensitive() returns true.
     * Since the method is protected we test it via a subclass that exposes it.
     */
    private static class Exposer<E> extends CompactCILinkedSet<E> {
        Exposer() { super(); }
        boolean exposeIsCaseInsensitive() { return super.isCaseInsensitive(); }
    }

    @Test
    public void testIsCaseInsensitiveProtected() {
        Exposer<String> set = new Exposer<>();
        assertTrue("isCaseInsensitive() should return true for CompactCILinkedSet", set.exposeIsCaseInsensitive());
    }
}

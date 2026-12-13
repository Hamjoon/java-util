package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.*;

public class CompactCIHashSetTest {

    private CompactCIHashSet<String> set;
    private int compactSize;

    /** Helper to obtain the protected compactSize() value via reflection. */
    private static int getCompactSize(CompactCIHashSet<?> s) {
        try {
            java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("compactSize");
            m.setAccessible(true);
            return (Integer) m.invoke(s);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Before
    public void setUp() {
        set = new CompactCIHashSet<>();
        compactSize = getCompactSize(set);
    }

    // -----------------------------------------------------------------
    //  Public constructors
    // -----------------------------------------------------------------
    @Test
    public void testEmptyConstructorCreatesEmptySet() {
        CompactCIHashSet<Integer> empty = new CompactCIHashSet<>();
        assertEquals("Newly constructed set should be empty", 0, empty.size());
        assertTrue("Newly constructed set should report isEmpty()", empty.isEmpty());
    }

    @Test
    public void testConstructorWithCollectionCopiesElementsCaseInsensitively() {
        List<String> source = Arrays.asList("Apple", "banana", "APPLE");
        CompactCIHashSet<String> fromCollection = new CompactCIHashSet<>(source);
        // "Apple" and "APPLE" are the same ignoring case, so only two distinct entries
        assertEquals("Set should contain 2 distinct case‑insensitive elements", 2, fromCollection.size());
        assertTrue(fromCollection.contains("apple"));
        assertTrue(fromCollection.contains("BANANA"));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrowsNPE() {
        new CompactCIHashSet<String>(null);
    }

    // -----------------------------------------------------------------
    //  add(E)
    // -----------------------------------------------------------------
    @Test
    public void testAddReturnsTrueOnNewElement() {
        assertTrue("Adding a new element should return true", set.add("Test"));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddReturnsFalseOnDuplicateIgnoringCase() {
        set.add("Case");
        assertFalse("Adding a duplicate element (different case) should return false", set.add("case"));
        assertEquals(1, set.size());
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullThrowsNPE() {
        set.add(null);
    }

    // -----------------------------------------------------------------
    //  contains(Object)
    // -----------------------------------------------------------------
    @Test
    public void testContainsIsCaseInsensitive() {
        set.add("HelloWorld");
        assertTrue(set.contains("helloworld"));
        assertTrue(set.contains("HELLOWORLD"));
        assertFalse(set.contains("Other"));
    }

    // -----------------------------------------------------------------
    //  remove(Object)
    // -----------------------------------------------------------------
    @Test
    public void testRemoveExistingElementReturnsTrue() {
        set.add("RemoveMe");
        assertTrue(set.remove("removeme"));
        assertEquals(0, set.size());
    }

    @Test
    public void testRemoveNonExistingElementReturnsFalse() {
        set.add("Exists");
        assertFalse(set.remove("doesNotExist"));
        assertEquals(1, set.size());
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveNullThrowsNPE() {
        set.remove(null);
    }

    // -----------------------------------------------------------------
    //  clear()
    // -----------------------------------------------------------------
    @Test
    public void testClearEmptiesSet() {
        set.add("One");
        set.add("Two");
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals(0, set.size());
    }

    // -----------------------------------------------------------------
    //  iterator()
    // -----------------------------------------------------------------
    @Test
    public void testIteratorReturnsAllElementsCaseInsensitively() {
        set.add("Alpha");
        set.add("Beta");
        Set<String> iterated = new HashSet<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertEquals(2, iterated.size());
        assertTrue(iterated.contains("Alpha"));
        assertTrue(iterated.contains("Beta"));
    }

    // -----------------------------------------------------------------
    //  size() / isEmpty()
    // -----------------------------------------------------------------
    @Test
    public void testSizeAndIsEmptyBehaviour() {
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        set.add("item");
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());
    }

    // -----------------------------------------------------------------
    //  Edge case: crossing the compactSize threshold
    // -----------------------------------------------------------------
    @Test
    public void testBehaviourWhenSizeExceedsCompactSize() {
        // Fill the set up to compactSize elements (all distinct ignoring case)
        for (int i = 0; i < compactSize; i++) {
            set.add("Key" + i);
        }
        assertEquals("Set should have compactSize elements", compactSize, set.size());

        // Adding one more element forces the internal delegate to switch to a HashSet
        set.add("Overflow");
        assertEquals(compactSize + 1, set.size());

        // Verify case‑insensitive behavior still holds after the switch
        assertTrue(set.contains("overflow"));
        assertTrue(set.contains("OVERFLOW"));
        assertTrue(set.remove("OVERFLOW"));
        assertEquals(compactSize, set.size());
    }

    // -----------------------------------------------------------------
    //  Edge case: adding many elements with varying case after switch
    // -----------------------------------------------------------------
    @Test
    public void testAddManyElementsWithCaseVariationsAfterSwitch() {
        // Force the switch early
        for (int i = 0; i <= compactSize; i++) {
            set.add("Item" + i);
        }
        assertEquals(compactSize + 1, set.size());

        // Add duplicate values using different case
        assertFalse("Adding duplicate with different case should return false", set.add("item0"));
        assertFalse(set.add("ITEM5"));
        assertEquals(compactSize + 1, set.size());

        // Ensure all original distinct values are still present
        for (int i = 0; i <= compactSize; i++) {
            assertTrue(set.contains("ITEM" + i));
        }
    }
}

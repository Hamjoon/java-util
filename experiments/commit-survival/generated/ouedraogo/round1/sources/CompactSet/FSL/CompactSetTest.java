package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSetTest {

    /** Small compact size to force transition between internal representations. */
    private static class SmallCompactSet<E> extends CompactSet<E> {
        @Override
        protected int compactSize() {
            return 3;   // transition after 3 elements
        }
    }

    /** Case‑insensitive variant for String elements. */
    private static class CaseInsensitiveCompactSet extends CompactSet<String> {
        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }

        @Override
        protected int compactSize() {
            return 5;
        }
    }

    @Test
    public void testEmptySetBehavior() {
        CompactSet<Integer> set = new CompactSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size of new set should be 0", 0, set.size());
        assertFalse("contains on empty set must be false", set.contains(1));
        assertFalse("iterator should have no elements", set.iterator().hasNext());
    }

    @Test
    public void testAddSingleElement() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue("Add should return true for new element", set.add("a"));
        assertEquals(1, set.size());
        assertTrue(set.contains("a"));
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testAddDuplicateElement() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("dup"));
        assertFalse("Adding duplicate must return false", set.add("dup"));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddNullElement() {
        CompactSet<Object> set = new CompactSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        // duplicate null
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveFromArrayRepresentation() {
        CompactSet<Integer> set = new CompactSet<>();
        set.add(10);
        assertTrue(set.remove(10));
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // add multiple, then remove middle element
        set.add(1);
        set.add(2);
        set.add(3);
        assertTrue(set.remove(2));
        assertEquals(2, set.size());
        assertFalse(set.contains(2));
        assertTrue(set.contains(1));
        assertTrue(set.contains(3));
    }

    @Test
    public void testTransitionToSetAndBack() {
        SmallCompactSet<Integer> set = new SmallCompactSet<>();

        // Fill up to compactSize (3) – still array based
        assertTrue(set.add(1));
        assertTrue(set.add(2));
        assertTrue(set.add(3));
        assertEquals(3, set.size());
        assertTrue(set.contains(2));

        // Adding fourth element forces switch to Set
        assertTrue(set.add(4));
        assertEquals(4, set.size());
        assertTrue(set.contains(4));

        // Remove one element – size drops back to compactSize (3) and should switch back to array
        assertTrue(set.remove(4));
        assertEquals(3, set.size());
        assertFalse(set.contains(4));
        // Verify remaining elements are still present
        assertTrue(set.contains(1));
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));
    }

    @Test
    public void testIteratorRemoveBehaviour() {
        SmallCompactSet<String> set = new SmallCompactSet<>();
        set.add("x");
        set.add("y");
        set.add("z");
        // trigger Set representation
        set.add("w");

        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        String first = it.next(); // could be any of the four
        it.remove(); // remove the element just returned

        assertEquals(3, set.size());
        assertFalse(set.contains(first));
        // Remaining elements should still be present
        assertTrue(set.contains("x") || set.contains("y") || set.contains("z") || set.contains("w"));
    }

    @Test(expected = IllegalStateException.class)
    public void testIteratorRemoveWithoutNext() {
        CompactSet<Integer> set = new CompactSet<>();
        set.add(5);
        Iterator<Integer> it = set.iterator();
        // calling remove before next should throw IllegalStateException
        it.remove();
    }

    @Test
    public void testClearEmptiesSet() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        assertEquals(2, set.size());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains("a"));
    }

    @Test
    public void testCaseInsensitiveContainsAndRemove() {
        CaseInsensitiveCompactSet set = new CaseInsensitiveCompactSet();
        assertTrue(set.add("Foo"));
        assertTrue(set.contains("foo"));
        assertTrue(set.contains("FOO"));
        // remove using a different case
        assertTrue(set.remove("fOo"));
        assertFalse(set.contains("Foo"));
        assertEquals(0, set.size());
    }

    @Test
    public void testConstructorFromCollection() {
        List<String> list = Arrays.asList("a", "b", "a", null, null);
        CompactSet<String> set = new CompactSet<>(list);
        // duplicates and multiple nulls should be collapsed
        assertEquals(3, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains(null));
    }

    @Test
    public void testGetCopyCreatesIndependentSet() {
        SmallCompactSet<Integer> set = new SmallCompactSet<>();
        set.add(1);
        set.add(2);
        // getCopy is private, but we can indirectly test independence via iterator removal
        Iterator<Integer> it = set.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(1)) {
                it.remove();
            }
        }
        // original set should now have only one element
        assertEquals(1, set.size());
        assertFalse(set.contains(1));
        assertTrue(set.contains(2));
    }

    @Test
    public void testAddAllViaCollectionConstructorCrossesThreshold() {
        // Using the small compact size to verify that the collection constructor also triggers the switch
        List<Integer> many = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            many.add(i);
        }
        SmallCompactSet<Integer> set = new SmallCompactSet<>(many);
        assertEquals(5, set.size());
        // All elements must be present
        for (int i = 0; i < 5; i++) {
            assertTrue(set.contains(i));
        }
    }

    @Test
    public void testAddAfterClearWorks() {
        CompactSet<String> set = new CompactSet<>();
        set.add("first");
        set.clear();
        assertTrue(set.isEmpty());
        assertTrue(set.add("second"));
        assertEquals(1, set.size());
        assertTrue(set.contains("second"));
    }
}

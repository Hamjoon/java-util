package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class CompactSetTest {

    // -------------------------------------------------------------------------
    // Basic construction and empty‑set behavior
    // -------------------------------------------------------------------------
    @Test
    public void testEmptySetInitially() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue("New set must be empty", set.isEmpty());
        assertEquals("Size of a new set must be 0", 0, set.size());
        assertFalse("contains on empty set must be false", set.contains("anything"));
    }

    @Test(expected = IllegalStateException.class)
    public void testIllegalCompactSizeThrows() {
        // compactSize() must be >= 2, so overriding it to 1 should cause an exception
        new CompactSet<String>() {
            @Override
            protected int compactSize() {
                return 1;
            }
        };
    }

    // -------------------------------------------------------------------------
    // add(..) and size()/contains()
    // -------------------------------------------------------------------------
    @Test
    public void testAddSingleElement() {
        CompactSet<Integer> set = new CompactSet<>();
        assertTrue(set.add(42));
        assertEquals(1, set.size());
        assertTrue(set.contains(42));
        assertFalse(set.isEmpty());
    }

    @Test
    public void testAddDuplicateElementIsRejected() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("hello"));
        assertFalse("Adding the same element again must return false", set.add("hello"));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddNullElement() {
        CompactSet<Object> set = new CompactSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
    }

    // -------------------------------------------------------------------------
    // Transition from Object[] to Set when size exceeds compactSize()
    // -------------------------------------------------------------------------
    @Test
    public void testTransitionToSetWhenExceedCompactSize() {
        CompactSet<Integer> set = new CompactSet<>();
        int limit = set.compactSize();          // default 80
        for (int i = 0; i <= limit; i++) {      // add limit+1 items
            assertTrue(set.add(i));
        }
        assertEquals(limit + 1, set.size());
        // Verify that all elements are present
        for (int i = 0; i <= limit; i++) {
            assertTrue("Set must contain element " + i, set.contains(i));
        }
    }

    // -------------------------------------------------------------------------
    // remove(..) when the internal representation is an array
    // -------------------------------------------------------------------------
    @Test
    public void testRemoveElementFromArray() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        set.add("c");
        assertEquals(3, set.size());

        assertTrue(set.remove("b"));
        assertEquals(2, set.size());
        assertFalse(set.contains("b"));
        assertTrue(set.contains("a"));
        assertTrue(set.contains("c"));
    }

    @Test
    public void testRemoveLastElementEmptiesSet() {
        CompactSet<String> set = new CompactSet<>();
        set.add("only");
        assertTrue(set.remove("only"));
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    // -------------------------------------------------------------------------
    // Transition back to array when size drops to compactSize()
    // -------------------------------------------------------------------------
    @Test
    public void testTransitionBackToArrayWhenSizeDrops() {
        CompactSet<Integer> set = new CompactSet<>();
        int limit = set.compactSize();

        // Fill beyond the limit to force Set usage
        for (int i = 0; i <= limit; i++) {
            set.add(i);
        }
        assertEquals(limit + 1, set.size());

        // Remove one element – size becomes exactly compactSize()
        assertTrue(set.remove(limit));
        assertEquals(limit, set.size());

        // The internal representation should now be an Object[].
        // We cannot access the private field directly, but the behavior must match an array:
        // Adding a new element that already exists must be rejected.
        assertFalse(set.add(limit - 1)); // duplicate
        assertTrue(set.add(limit + 1));  // new element
        assertTrue(set.contains(limit + 1));
        assertEquals(limit + 1, set.size());
    }

    // -------------------------------------------------------------------------
    // iterator() behavior including remove()
    // -------------------------------------------------------------------------
    @Test
    public void testIteratorTraversesAllElements() {
        CompactSet<String> set = new CompactSet<>();
        List<String> expected = Arrays.asList("one", "two", "three");
        for (String s : expected) {
            set.add(s);
        }

        List<String> actual = new ArrayList<>();
        for (String s : set) {
            actual.add(s);
        }

        // Order is not guaranteed (HashSet semantics), so compare as Sets
        assertThat(new HashSet<>(actual), is(equalTo(new HashSet<>(expected))));
        assertEquals(expected.size(), actual.size());
    }

    @Test
    public void testIteratorRemoveDeletesCurrentElement() {
        CompactSet<Integer> set = new CompactSet<>();
        for (int i = 0; i < 5; i++) {
            set.add(i);
        }
        Iterator<Integer> iter = set.iterator();
        while (iter.hasNext()) {
            Integer val = iter.next();
            if (val % 2 == 0) { // remove even numbers
                iter.remove();
            }
        }
        assertEquals(2, set.size()); // only 1 and 3 should remain
        assertTrue(set.contains(1));
        assertTrue(set.contains(3));
        assertFalse(set.contains(0));
        assertFalse(set.contains(2));
        assertFalse(set.contains(4));
    }

    @Test(expected = IllegalStateException.class)
    public void testIteratorRemoveWithoutNextThrows() {
        CompactSet<String> set = new CompactSet<>();
        set.add("x");
        Iterator<String> it = set.iterator();
        it.remove(); // should throw IllegalStateException
    }

    // -------------------------------------------------------------------------
    // clear()
    // -------------------------------------------------------------------------
    @Test
    public void testClearEmptiesTheSet() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains("a"));
    }

    // -------------------------------------------------------------------------
    // Case‑insensitive behavior via subclass override
    // -------------------------------------------------------------------------
    @Test
    public void testCaseInsensitiveContains() {
        CompactSet<String> set = new CompactSet<String>() {
            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }
        };
        assertTrue(set.add("Hello"));
        assertTrue(set.contains("hello")); // different case, should match
        assertTrue(set.contains("HeLLo"));
        // Duplicate (different case) must be rejected
        assertFalse(set.add("HELLO"));
        assertEquals(1, set.size());
    }

    // -------------------------------------------------------------------------
    // Verify that getCopy() used by iterator works for both internal representations
    // -------------------------------------------------------------------------
    @Test
    public void testIteratorWorksBothBeforeAndAfterTransition() {
        CompactSet<Integer> set = new CompactSet<>();
        int limit = set.compactSize();

        // Add elements up to the limit (array representation)
        for (int i = 0; i < limit; i++) {
            set.add(i);
        }
        // Verify iterator works in array mode
        Set<Integer> before = new HashSet<>();
        for (Integer i : set) {
            before.add(i);
        }
        assertEquals(limit, before.size());

        // Add one more element to trigger transition to Set
        set.add(limit);
        assertEquals(limit + 1, set.size());

        // Verify iterator works in Set mode
        Set<Integer> after = new HashSet<>();
        for (Integer i : set) {
            after.add(i);
        }
        assertEquals(limit + 1, after.size());
    }
}

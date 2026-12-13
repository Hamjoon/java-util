package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.*;

public class CompactSetTest {

    /* ----------------------------------------------------------------------
     *  Public methods of CompactSet<E> (including constructors)
     * ----------------------------------------------------------------------
     *
     *  public CompactSet()
     *  public CompactSet(Collection<E> other)
     *  public int size()
     *  public boolean isEmpty()
     *  public boolean contains(Object item)
     *  public Iterator<E> iterator()
     *  public boolean add(E item)
     *  public boolean remove(Object item)
     *  public void clear()
     *
     * ---------------------------------------------------------------------- */

    /** Basic behaviour of an empty CompactSet */
    @Test
    public void testEmptySet() {
        CompactSet<String> set = new CompactSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains("anything"));
        assertFalse(set.iterator().hasNext());
    }

    /** Adding elements, checking size, contains and duplicate handling */
    @Test
    public void testAddAndContains() {
        CompactSet<Integer> set = new CompactSet<>();
        assertTrue(set.add(10));
        assertEquals(1, set.size());
        assertTrue(set.contains(10));

        // duplicate add must return false and not change size
        assertFalse(set.add(10));
        assertEquals(1, set.size());
    }

    /** Adding a null element is allowed */
    @Test
    public void testAddNullElement() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add(null));
        assertEquals(1, set.size());
        assertTrue(set.contains(null));
    }

    /** Constructor that takes a Collection should add all distinct elements */
    @Test
    public void testConstructorWithCollection() {
        List<String> list = Arrays.asList("a", "b", "a", "c");
        CompactSet<String> set = new CompactSet<>(list);
        // Set semantics: duplicates are ignored
        assertEquals(3, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains("c"));
    }

    /** clear() empties the set */
    @Test
    public void testClear() {
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        set.add(2);
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /** iterator.remove() before next() must throw IllegalStateException */
    @Test(expected = IllegalStateException.class)
    public void testIteratorRemoveBeforeNextThrows() {
        CompactSet<String> set = new CompactSet<>();
        set.add("x");
        Iterator<String> it = set.iterator();
        it.remove(); // should throw
    }

    /** iterator.remove() after next() removes the element from the set */
    @Test
    public void testIteratorRemoveAfterNext() {
        CompactSet<String> set = new CompactSet<>();
        set.add("first");
        set.add("second");
        Iterator<String> it = set.iterator();
        String next = it.next();
        it.remove(); // remove the element returned by next()
        assertFalse(set.contains(next));
        assertEquals(1, set.size());
    }

    /** Adding more elements than compactSize() forces conversion from array to Set */
    @Test
    public void testTransitionArrayToSet() throws Exception {
        // Subclass CompactSet to make compactSize small for testing
        CompactSet<Integer> set = new CompactSet<Integer>() {
            @Override
            protected int compactSize() { return 5; }
        };

        // add exactly compactSize elements – still using Object[]
        for (int i = 0; i < 5; i++) {
            assertTrue(set.add(i));
        }
        assertEquals(5, set.size());

        // Verify internal representation is still an Object[]
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);
        Object internal = valField.get(set);
        assertTrue(internal instanceof Object[]);

        // Adding one more element triggers switch to a Set
        assertTrue(set.add(5));
        assertEquals(6, set.size());
        internal = valField.get(set);
        assertTrue(internal instanceof Set);
    }

    /** Removing elements to compactSize() forces conversion from Set back to array */
    @Test
    public void testTransitionSetToArrayOnRemoval() throws Exception {
        CompactSet<Integer> set = new CompactSet<Integer>() {
            @Override
            protected int compactSize() { return 5; }
        };

        // Fill beyond compactSize to force Set usage
        for (int i = 0; i < 6; i++) {
            set.add(i);
        }
        assertEquals(6, set.size());

        // Verify we are in Set mode
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);
        Object internal = valField.get(set);
        assertTrue(internal instanceof Set);

        // Remove one element – size becomes compactSize (5) and should switch back to array
        assertTrue(set.remove(0));
        assertEquals(5, set.size());
        internal = valField.get(set);
        assertTrue(internal instanceof Object[]);
    }

    /** Removing a non‑existent element must return false and leave the set unchanged */
    @Test
    public void testRemoveNonExistingReturnsFalse() {
        CompactSet<String> set = new CompactSet<>();
        set.add("present");
        assertFalse(set.remove("absent"));
        assertEquals(1, set.size());
    }

    /** String comparison respects case sensitivity (default is case‑sensitive) */
    @Test
    public void testStringCaseSensitivity() {
        CompactSet<String> set = new CompactSet<>();
        set.add("Hello");
        assertTrue(set.contains("Hello"));
        assertFalse(set.contains("hello"));
    }

    /** CompactSet constructor must throw IllegalStateException when compactSize()<2 */
    @Test(expected = IllegalStateException.class)
    public void testConstructorInvalidCompactSize() {
        new CompactSet<Object>() {
            @Override
            protected int compactSize() { return 1; } // invalid, triggers exception
        };
    }

    /** The contains method works correctly for null and for objects not present */
    @Test
    public void testContainsEdgeCases() {
        CompactSet<Object> set = new CompactSet<>();
        set.add(null);
        set.add(new Integer(42));
        assertTrue(set.contains(null));
        assertTrue(set.contains(42));
        assertFalse(set.contains(99));
    }
}

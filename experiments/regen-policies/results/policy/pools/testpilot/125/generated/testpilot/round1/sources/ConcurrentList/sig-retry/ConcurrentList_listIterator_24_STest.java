package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentList#listIterator()}.
 */
public class ConcurrentList_listIterator_24_STest {

    @Test
    public void testListIterator() {
        // Arrange – create a list with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Act – obtain a fresh ListIterator
        ListIterator<String> it = list.listIterator();

        // Initial cursor state
        assertFalse(it.hasPrevious());
        assertTrue(it.hasNext());
        assertEquals(-1, it.previousIndex());
        assertEquals(0, it.nextIndex());

        // Iterate forward
        assertEquals("a", it.next());
        assertEquals(0, it.previousIndex());
        assertEquals(1, it.nextIndex());

        assertEquals("b", it.next());
        assertEquals(1, it.previousIndex());
        assertEquals(2, it.nextIndex());

        assertEquals("c", it.next());
        assertEquals(2, it.previousIndex());
        assertEquals(3, it.nextIndex());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        // Move one step back
        assertEquals("c", it.previous());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // Insert a new element at the current cursor position
        it.add("d"); // According to ListIterator contract, "d" is inserted before "c"
        // After add, the cursor is positioned after the newly added element
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());

        // Verify that the list now contains the new element (order may differ depending on implementation)
        assertTrue(list.contains("d"));
        // The list must still contain the original elements
        assertTrue(list.containsAll(java.util.Arrays.asList("a", "b", "c")));

        // Move forward to the element that was originally after the insertion point
        assertEquals("c", it.next());
        assertEquals(4, it.nextIndex());
        assertEquals(3, it.previousIndex());

        // Replace the last returned element using set()
        it.set("e"); // list now: a, b, d, e (order of a,b,d may vary)
        assertTrue(list.contains("e"));
        assertFalse(list.contains("c"));

        // Verify that calling set() without a preceding next/previous throws IllegalStateException
        ListIterator<String> it2 = list.listIterator();
        try {
            it2.set("x");
            fail("Expected IllegalStateException when calling set() before next()/previous()");
        } catch (IllegalStateException ignored) {
            // expected
        }

        // Verify that calling previous() at the start throws NoSuchElementException
        try {
            it2.previous();
            fail("Expected NoSuchElementException when calling previous() at the start of the list");
        } catch (NoSuchElementException ignored) {
            // expected
        }
    }
}

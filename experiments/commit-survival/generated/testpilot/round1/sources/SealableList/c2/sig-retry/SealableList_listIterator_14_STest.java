package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;
import java.util.Arrays;

/**
 * Fixed test for {@link SealableList#listIterator()}.
 * <p>
 * The original test used generics and a {@code seal()} method that are not
 * present in the version of {@code SealableList} provided by the library.
 * This version uses the raw type and removes the sealing checks, keeping
 * the iterator behavior verification.
 */
public class SealableList_listIterator_14_STest {

    @Test
    public void testListIterator() {
        // Create a SealableList and populate it
        SealableList list = new SealableList();
        list.addAll(Arrays.asList(1, 2, 3));

        // Obtain a ListIterator and verify forward iteration order
        ListIterator it = list.listIterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());

        // Remove the element that was just returned (2)
        it.remove();
        assertEquals(2, list.size());
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(3), list.get(1));

        // Add a new element (4) at the current iterator position
        it.add(4);
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(4), list.get(1));

        // Verify backward iteration works correctly
        assertTrue(it.hasPrevious());
        assertEquals(Integer.valueOf(4), it.previous());
        assertEquals(Integer.valueOf(1), it.previous());
        assertFalse(it.hasPrevious());
    }
}

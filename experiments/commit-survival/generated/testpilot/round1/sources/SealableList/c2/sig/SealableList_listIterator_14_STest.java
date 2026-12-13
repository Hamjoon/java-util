package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;
import java.util.Arrays;

public class SealableList_listIterator_14_STest {

    @Test
    public void testListIterator() {
        // Create a SealableList and populate it
        SealableList<Integer> list = new SealableList<>();
        list.addAll(Arrays.asList(1, 2, 3));

        // Obtain a ListIterator and verify forward iteration order
        ListIterator<Integer> it = list.listIterator();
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

        // Seal the list – after sealing, mutating operations on the iterator must fail
        list.seal();

        ListIterator<Integer> sealedIt = list.listIterator();
        // The iterator should still be able to read elements
        assertEquals(Integer.valueOf(1), sealedIt.next());

        // Mutating operations must now throw UnsupportedOperationException
        try {
            sealedIt.remove();
            fail("Expected UnsupportedOperationException after list is sealed");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            sealedIt.add(5);
            fail("Expected UnsupportedOperationException after list is sealed");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            sealedIt.set(10);
            fail("Expected UnsupportedOperationException after list is sealed");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}

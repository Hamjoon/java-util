package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;
import java.util.NoSuchElementException;

public class SealableList_listIterator_14_STest {

    @Test
    public void testListIterator() {
        // Create a SealableList and populate it
        SealableList<Integer> list = new SealableList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Obtain a ListIterator
        ListIterator<Integer> it = list.listIterator();

        // Verify forward iteration
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(20), it.next());
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(30), it.next());
        assertFalse(it.hasNext());

        // Verify that calling next() now throws NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() at end of list");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Verify backward iteration
        assertTrue(it.hasPrevious());
        assertEquals(Integer.valueOf(30), it.previous());
        assertTrue(it.hasPrevious());
        assertEquals(Integer.valueOf(20), it.previous());
        assertTrue(it.hasPrevious());
        assertEquals(Integer.valueOf(10), it.previous());
        assertFalse(it.hasPrevious());

        // Test remove before sealing works
        it = list.listIterator(); // reset iterator
        assertEquals(Integer.valueOf(10), it.next());
        it.remove(); // remove element 10
        assertEquals(2, list.size());
        assertEquals(Integer.valueOf(20), list.get(0));
        assertEquals(Integer.valueOf(30), list.get(1));

        // Seal the list and verify that iterator modifications are prohibited
        list.seal();

        it = list.listIterator(); // new iterator after sealing
        assertEquals(Integer.valueOf(20), it.next());

        // remove() should now throw UnsupportedOperationException
        try {
            it.remove();
            fail("Expected UnsupportedOperationException when removing from a sealed list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // set() should also throw UnsupportedOperationException
        try {
            it.set(99);
            fail("Expected UnsupportedOperationException when setting on a sealed list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // add() should also throw UnsupportedOperationException
        try {
            it.add(99);
            fail("Expected UnsupportedOperationException when adding on a sealed list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}

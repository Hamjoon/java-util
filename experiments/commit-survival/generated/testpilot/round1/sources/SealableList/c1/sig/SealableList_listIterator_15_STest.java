package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class SealableList_listIterator_15_STest {

    @Test
    public void testListIterator() {
        // Create a SealableList and populate it
        SealableList<Integer> list = new SealableList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Obtain an iterator starting at index 1
        ListIterator<Integer> it = list.listIterator(1);
        assertTrue(it.hasPrevious());
        assertTrue(it.hasNext());

        // Verify forward navigation
        assertEquals(Integer.valueOf(2), it.next());

        // Verify backward navigation returns the same element
        assertEquals(Integer.valueOf(2), it.previous());

        // Use set() to replace the element at index 1
        it.next();               // move to element 2 again
        it.set(20);
        assertEquals(Integer.valueOf(20), list.get(1));

        // Use add() to insert a new element after the current position
        it.add(30);
        assertEquals(4, list.size());
        assertEquals(Integer.valueOf(30), list.get(2));

        // Remove the element we just added
        it.previous();           // move to 30
        it.previous();           // move to 20
        it.remove();
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(30), list.get(1));

        // Verify that illegal indices throw IndexOutOfBoundsException
        try {
            list.listIterator(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            list.listIterator(5);
            fail("Expected IndexOutOfBoundsException for index greater than size");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // Seal the list and ensure the iterator becomes read‑only
        list.seal();
        ListIterator<Integer> sealedIt = list.listIterator(0);
        assertEquals(Integer.valueOf(1), sealedIt.next());

        // Any mutating operation after sealing should fail
        try {
            sealedIt.set(99);
            fail("Expected exception when calling set() on a sealed list");
        } catch (Exception e) {
            assertTrue(e instanceof UnsupportedOperationException || e instanceof IllegalStateException);
        }

        try {
            sealedIt.add(99);
            fail("Expected exception when calling add() on a sealed list");
        } catch (Exception e) {
            assertTrue(e instanceof UnsupportedOperationException || e instanceof IllegalStateException);
        }

        try {
            sealedIt.remove();
            fail("Expected exception when calling remove() on a sealed list");
        } catch (Exception e) {
            assertTrue(e instanceof UnsupportedOperationException || e instanceof IllegalStateException);
        }
    }
}

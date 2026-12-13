package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class SealableList_listIterator_15_SBTest {

    @Test
    public void testListIterator() {
        // create a sealable list with three elements
        SealableList<String> list = new SealableList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // obtain an iterator starting at index 1 and verify its state
        ListIterator<String> it = list.listIterator(1);
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
        assertEquals("a", it.previous());   // moves back to element at index 0
        assertEquals("b", it.next());       // moves forward to element at index 1

        // before sealing, the iterator must allow modification (remove)
        it = list.listIterator();
        assertEquals("a", it.next());
        it.remove();                         // remove the first element
        assertEquals(2, list.size());
        assertFalse(list.contains("a"));

        // seal the list – further modifications should be prohibited
        list.seal();

        // after sealing, any mutating operation via the iterator must throw
        it = list.listIterator();
        assertEquals("b", it.next());        // read‑only operation still works
        try {
            it.remove();                     // attempt to modify sealed list
            fail("Expected IllegalStateException when removing from a sealed list");
        } catch (IllegalStateException expected) {
            // expected exception – list is sealed
        }
    }
}

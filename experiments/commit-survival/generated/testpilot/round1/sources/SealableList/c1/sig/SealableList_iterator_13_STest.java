package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

public class SealableList_iterator_13_STest {

    @Test
    public void testIterator() {
        // create a SealableList and populate it
        SealableList<String> list = new SealableList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // verify normal iteration order
        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());

        // verify that remove works before the list is sealed
        it = list.iterator();
        assertEquals("a", it.next());
        it.remove();                     // should remove the first element
        assertEquals(2, list.size());
        assertEquals("b", list.get(0));
        assertEquals("c", list.get(1));

        // seal the list and verify that iterator.remove() now throws
        list.seal();
        it = list.iterator();
        assertEquals("b", it.next());
        try {
            it.remove();
            fail("Expected UnsupportedOperationException when removing from a sealed list");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}

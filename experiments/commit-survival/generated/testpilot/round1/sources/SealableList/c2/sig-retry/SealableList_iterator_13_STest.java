package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Tests for {@link SealableList#iterator()}.
 */
public class SealableList_iterator_13_STest {

    @Test
    public void testIterator() {
        // Create a SealableList and populate it with known values
        SealableList<String> list = new SealableList<String>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Obtain an iterator and verify the traversal order
        Iterator<String> it = list.iterator();

        assertTrue("Iterator should have a first element", it.hasNext());
        assertEquals("alpha", it.next());

        assertTrue("Iterator should have a second element", it.hasNext());
        assertEquals("beta", it.next());

        assertTrue("Iterator should have a third element", it.hasNext());
        assertEquals("gamma", it.next());

        // After the last element, hasNext must be false and next() must throw
        assertFalse("Iterator should be exhausted", it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() on exhausted iterator");
        } catch (NoSuchElementException expected) {
            // expected behaviour
        }

        // Seal the list – after sealing, the iterator must not support remove()
        // SealableList implements the Sealable interface, which provides the seal() method.
        ((Sealable) list).seal();

        Iterator<String> sealedIt = list.iterator();

        try {
            sealedIt.remove();
            fail("Expected UnsupportedOperationException when calling remove() on iterator of a sealed list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}

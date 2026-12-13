package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.ListIterator;

public class SealableList_listIterator_14_SBTest {

    @Test
    public void testListIterator() {
        // create a SealableList backed by a mutable ArrayList
        // SealableList in this version is not generic, so we use the raw type.
        SealableList sealable = new SealableList(new ArrayList<String>());

        // populate the list
        sealable.add("a");
        sealable.add("b");
        sealable.add("c");

        // obtain a list iterator and verify forward iteration
        ListIterator<String> it = sealable.listIterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());

        // verify backward iteration
        assertTrue(it.hasPrevious());
        assertEquals("c", it.previous());
        assertTrue(it.hasPrevious());
        assertEquals("b", it.previous());
        assertTrue(it.hasPrevious());
        assertEquals("a", it.previous());
        assertFalse(it.hasPrevious());

        // modifications via iterator should work before sealing
        it.next(); // point to "a"
        it.set("A"); // replace "a" with "A"
        assertEquals("A", sealable.get(0));

        it.add("X"); // insert after "A"
        assertEquals("X", sealable.get(1));
        assertEquals(4, sealable.size());

        // now seal the list – the seal method is defined in the Sealable interface
        ((Sealable) sealable).seal();

        // obtain a new iterator after sealing
        ListIterator<String> sealedIt = sealable.listIterator();

        // forward iteration should still work
        assertTrue(sealedIt.hasNext());
        assertEquals("A", sealedIt.next());

        // attempts to modify via iterator must fail
        try {
            sealedIt.remove();
            fail("Expected exception when calling remove() on a sealed list iterator");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalStateException || e instanceof UnsupportedOperationException);
        }

        try {
            sealedIt.set("Z");
            fail("Expected exception when calling set() on a sealed list iterator");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalStateException || e instanceof UnsupportedOperationException);
        }

        try {
            sealedIt.add("Y");
            fail("Expected exception when calling add() on a sealed list iterator");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalStateException || e instanceof UnsupportedOperationException);
        }
    }
}

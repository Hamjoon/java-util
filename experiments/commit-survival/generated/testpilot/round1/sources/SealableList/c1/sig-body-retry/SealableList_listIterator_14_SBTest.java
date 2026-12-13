package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.ListIterator;
import java.lang.reflect.Method;

public class SealableList_listIterator_14_SBTest {

    @Test
    public void testListIterator() {
        // Prepare a SealableList with some elements
        ArrayList<Integer> backing = new ArrayList<>();
        SealableList<Integer> sealable = new SealableList<Integer>(backing);
        sealable.add(10);
        sealable.add(20);
        sealable.add(30);

        // Obtain a list iterator and exercise normal mutable operations
        ListIterator<Integer> it = sealable.listIterator();

        // Verify forward iteration
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());

        // Remove the element we just visited
        it.remove();
        assertEquals(2, sealable.size());
        assertEquals(Integer.valueOf(20), sealable.get(0));
        assertEquals(Integer.valueOf(30), sealable.get(1));

        // Add a new element at the current cursor position
        it.add(15);
        assertEquals(3, sealable.size());
        assertEquals(Integer.valueOf(15), sealable.get(0));
        assertEquals(Integer.valueOf(20), sealable.get(1));
        assertEquals(Integer.valueOf(30), sealable.get(2));

        // Seal the list – further structural modifications must be prohibited
        try {
            Method sealMethod = sealable.getClass().getMethod("seal");
            sealMethod.invoke(sealable);
        } catch (Exception e) {
            fail("Unable to seal the list via reflection: " + e);
        }

        // The iterator should now reject mutating operations
        // 1. remove()
        try {
            it.remove();
            fail("Expected IllegalStateException when calling remove() on a sealed list iterator");
        } catch (IllegalStateException expected) {
            // expected
        }

        // 2. set()
        // Move the iterator forward to a valid element
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(20), it.next());
        try {
            it.set(25);
            fail("Expected IllegalStateException when calling set() on a sealed list iterator");
        } catch (IllegalStateException expected) {
            // expected
        }

        // 3. add()
        try {
            it.add(99);
            fail("Expected IllegalStateException when calling add() on a sealed list iterator");
        } catch (IllegalStateException expected) {
            // expected
        }

        // Verify that read‑only operations still work after sealing
        assertTrue(it.hasPrevious());
        assertEquals(Integer.valueOf(20), it.previous());
        assertEquals(3, sealable.size());
        assertEquals(Integer.valueOf(15), sealable.get(0));
        assertEquals(Integer.valueOf(20), sealable.get(1));
        assertEquals(Integer.valueOf(30), sealable.get(2));
    }
}

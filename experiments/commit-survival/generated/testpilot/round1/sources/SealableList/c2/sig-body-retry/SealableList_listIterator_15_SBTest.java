package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/**
 * Tests for {@link SealableList#listIterator(int)}.
 */
public class SealableList_listIterator_15_SBTest {

    @Test
    public void testListIterator() {
        // Prepare a mutable backing list
        List<String> backing = new ArrayList<>();
        backing.add("alpha");
        backing.add("beta");
        backing.add("gamma");
        backing.add("delta");

        // Wrap it with SealableList – use explicit generic type to avoid inference issues
        SealableList<String> sealable = new SealableList<String>(backing);

        // Obtain a ListIterator starting at index 2 (element "gamma")
        ListIterator<String> it = sealable.listIterator(2);

        // Verify iterator state before any modifications
        assertTrue(it.hasPrevious());
        assertEquals("beta", it.previous()); // moves back to index 1
        assertTrue(it.hasNext());
        assertEquals("beta", it.next()); // back to index 2 ("gamma")
        assertEquals("gamma", it.next()); // now at index 3 ("delta")

        // Mutating operations should work while the list is not sealed
        it.previous(); // move back to "gamma"
        it.set("GAMMA"); // replace "gamma" with "GAMMA"
        assertEquals("GAMMA", backing.get(2));

        it.add("epsilon"); // insert after "GAMMA"
        assertEquals("epsilon", backing.get(3));
        assertEquals(5, backing.size());

        // Remove the element we just added
        it.previous(); // point to "epsilon"
        it.remove();
        assertEquals(4, backing.size());
        assertFalse(backing.contains("epsilon"));

        // Seal the list and verify that further mutating operations are prohibited
        sealable.seal();

        ListIterator<String> sealedIt = sealable.listIterator(0);
        assertTrue(sealedIt.hasNext());
        assertEquals("alpha", sealedIt.next());

        // The following mutating calls must throw IllegalStateException (or UnsupportedOperationException)
        try {
            sealedIt.remove();
            fail("Expected IllegalStateException when removing from a sealed list iterator");
        } catch (IllegalStateException | UnsupportedOperationException expected) {
            // expected
        }

        try {
            sealedIt.set("ALPHA");
            fail("Expected IllegalStateException when setting on a sealed list iterator");
        } catch (IllegalStateException | UnsupportedOperationException expected) {
            // expected
        }

        try {
            sealedIt.add("zeta");
            fail("Expected IllegalStateException when adding to a sealed list iterator");
        } catch (IllegalStateException | UnsupportedOperationException expected) {
            // expected
        }

        // Verify that read‑only operations still work after sealing
        assertTrue(sealedIt.hasNext());
        assertEquals("beta", sealedIt.next());
    }
}

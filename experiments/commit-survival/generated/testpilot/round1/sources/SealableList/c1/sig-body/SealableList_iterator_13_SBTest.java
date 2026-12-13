package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests the iterator returned by {@link SealableList#iterator()}.
 * The iterator must:
 *   1. Return the elements in the order they were added.
 *   2. Allow element removal while the list is not sealed.
 *   3. Throw {@link UnsupportedOperationException} on remove after the list has been sealed.
 */
public class SealableList_iterator_13_SBTest {

    @Test
    public void testIterator() {
        // --------------------------------------------------------------------
        // 1. Build a SealableList with known contents.
        // --------------------------------------------------------------------
        List<String> backing = new ArrayList<>();
        SealableList<String> sealable = new SealableList<>(backing);
        sealable.add("alpha");
        sealable.add("beta");
        sealable.add("gamma");

        // --------------------------------------------------------------------
        // 2. Verify normal iterator traverses elements in insertion order.
        // --------------------------------------------------------------------
        Iterator<String> it = sealable.iterator();
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());
        assertTrue(it.hasNext());
        assertEquals("beta", it.next());
        assertTrue(it.hasNext());
        assertEquals("gamma", it.next());
        assertFalse(it.hasNext());

        // --------------------------------------------------------------------
        // 3. Verify that remove works while the list is still mutable.
        // --------------------------------------------------------------------
        // Re‑obtain iterator because the previous one is exhausted.
        it = sealable.iterator();
        assertEquals("alpha", it.next());
        it.remove(); // should remove "alpha"
        assertThat(sealable, contains("beta", "gamma"));

        // --------------------------------------------------------------------
        // 4. Seal the list and ensure the iterator now disallows removal.
        // --------------------------------------------------------------------
        sealable.seal(); // make the list immutable

        it = sealable.iterator();
        assertEquals("beta", it.next());
        // The next call to remove must fail with UnsupportedOperationException.
        try {
            it.remove();
            fail("Expected UnsupportedOperationException when removing from a sealed list");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // The remaining elements must still be accessible.
        assertEquals("gamma", it.next());
        assertFalse(it.hasNext());
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#iterator()}.
 */
public class SealableNavigableSet_iterator_17_STest {

    @Test
    public void testIterator() {
        // Create a SealableNavigableSet backed by a TreeSet (which provides the natural ordering)
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());

        // Populate it with unordered integers.
        set.add(3);
        set.add(1);
        set.add(2);

        // Verify that the iterator returns the elements in the natural (sorted) order.
        Iterator<Integer> it = set.iterator();
        List<Integer> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals("Iterator should return elements in sorted order",
                     List.of(1, 2, 3), iterated);

        // After sealing, the iterator should still be usable for reading,
        // but its remove operation must be prohibited.
        // The seal operation is defined in the Sealable interface; we cast to that
        // to avoid compile‑time coupling to a concrete method name.
        ((Sealable) set).seal();   // make the set immutable

        Iterator<Integer> sealedIt = set.iterator();
        assertTrue("Iterator should have elements after sealing", sealedIt.hasNext());
        sealedIt.next(); // advance once

        try {
            sealedIt.remove();
            fail("Iterator.remove() should throw UnsupportedOperationException after the set is sealed");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }
    }
}

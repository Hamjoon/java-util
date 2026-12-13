package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Set;

public class CompactSet_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // create a set with three distinct elements
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals(3, set.size());

        // -----------------------------------------------------------------
        // 1) basic iteration – collect all elements returned by the iterator
        // -----------------------------------------------------------------
        Iterator<Integer> it = set.iterator();
        Set<Integer> iterated = new HashSet<>();
        while (it.hasNext()) {
            Integer v = it.next();
            assertNotNull(v);
            iterated.add(v);
        }
        // the iterator must have visited exactly the three elements we added
        assertEquals(set, iterated);

        // --------------------------------------------------------------
        // 2) remove() after next() – element should disappear from the set
        // --------------------------------------------------------------
        it = set.iterator();
        assertTrue(it.hasNext());
        Integer first = it.next();          // capture the element we will remove
        it.remove();                         // remove it via the iterator
        assertFalse(set.contains(first));   // the set no longer contains it
        assertEquals(2, set.size());

        // The iterator should still be usable after a successful remove()
        Set<Integer> remaining = new HashSet<>();
        while (it.hasNext()) {
            remaining.add(it.next());
        }
        // remaining must be exactly the two elements that were not removed
        assertEquals(set, remaining);

        // --------------------------------------------------------------
        // 3) IllegalStateException when remove() is called before next()
        // --------------------------------------------------------------
        it = set.iterator();
        try {
            it.remove();                     // illegal – no next() called yet
            fail("Expected IllegalStateException when calling remove() before next()");
        } catch (IllegalStateException e) {
            // expected exception – test passes
            assertEquals("remove() called on an Iterator before calling next()", e.getMessage());
        }
    }
}

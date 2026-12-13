package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#iterator()}.
 */
public class ConcurrentNavigableSetNullSafe_iterator_8_STest {

    @Test
    public void testIterator() {
        // Create a backing concurrent navigable set and wrap it with the null‑safe wrapper.
        ConcurrentSkipListSet<String> backing = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Populate the set with a known ordering.
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Obtain the iterator.
        Iterator<String> it = set.iterator();

        // Verify that the iterator returns the elements in the natural (sorted) order.
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals("Iterator should return three elements", 3, iterated.size());
        assertEquals("First element should be 'alpha'", "alpha", iterated.get(0));
        assertEquals("Second element should be 'beta'", "beta", iterated.get(1));
        assertEquals("Third element should be 'gamma'", "gamma", iterated.get(2));

        // Verify that remove() works via the iterator.
        Iterator<String> it2 = set.iterator();
        while (it2.hasNext()) {
            String val = it2.next();
            if ("beta".equals(val)) {
                it2.remove(); // remove 'beta' through the iterator
                break;
            }
        }
        // After removal, the set should contain only the remaining two elements.
        assertFalse("Set should no longer contain 'beta'", set.contains("beta"));
        assertTrue("Set should still contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should still contain 'gamma'", set.contains("gamma"));
        assertEquals("Set size should be 2 after removal", 2, set.size());

        // Verify that an iterator on an empty set behaves correctly.
        set.clear();
        Iterator<String> emptyIt = set.iterator();
        assertFalse("Iterator on empty set should have no next element", emptyIt.hasNext());
    }
}

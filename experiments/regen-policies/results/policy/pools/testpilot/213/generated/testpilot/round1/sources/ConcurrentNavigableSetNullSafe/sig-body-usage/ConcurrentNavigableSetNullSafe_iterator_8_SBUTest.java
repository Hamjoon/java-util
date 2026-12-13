package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableSetNullSafe_iterator_8_SBUTest {

    @Test
    public void testIterator() {
        // Create a null‑safe concurrent navigable set and add a mix of values, including null.
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("alpha");
        set.add(null);
        set.add("beta");

        // Obtain an iterator and walk through the elements, collecting them.
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The iterator must have returned exactly the three elements we inserted.
        // Order is not guaranteed for a set, so we use a matcher that ignores order.
        assertThat(iterated, containsInAnyOrder("alpha", "beta", null));

        // Verify that the iterator's remove() method actually removes the element
        // from the underlying set. We'll remove the first element returned by a fresh iterator.
        Iterator<String> it2 = set.iterator();
        assertTrue(it2.hasNext());
        String first = it2.next();          // capture the element to be removed
        it2.remove();                       // remove it via the iterator

        // The set should now contain only the two remaining elements.
        assertEquals(2, set.size());
        assertFalse(set.contains(first));

        // The remaining elements should be the other two we originally added.
        List<String> remaining = new ArrayList<>();
        for (String s : set) {
            remaining.add(s);
        }
        // Build the expected collection dynamically (original minus the removed one)
        List<String> expected = new ArrayList<>();
        expected.add("alpha");
        expected.add("beta");
        expected.add(null);
        expected.remove(first); // remove the element we deleted

        assertThat(remaining, containsInAnyOrder(expected.toArray()));
    }
}

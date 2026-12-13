package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the iterator() implementation of {@link ConcurrentNavigableSetNullSafe}.
 */
public class ConcurrentNavigableSetNullSafe_iterator_8_SBTest {

    @Test
    public void testIterator() {
        // Create a null‑safe navigable set and add a mix of normal values and a null.
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("b");
        set.add(null);
        set.add("a");

        // Collect all elements returned by the iterator.
        List<String> collected = new ArrayList<>();
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // The iterator must return the three elements, with the original null restored.
        assertThat(collected, Matchers.containsInAnyOrder(null, "a", "b"));

        // Verify that the iterator's remove() correctly deletes the element from the set.
        Iterator<String> it2 = set.iterator();
        assertTrue(it2.hasNext());
        String first = it2.next();   // remove the first element returned
        it2.remove();

        // After removal the set should contain exactly the remaining two elements.
        assertEquals(2, set.size());
        assertFalse(set.contains(first));
    }
}

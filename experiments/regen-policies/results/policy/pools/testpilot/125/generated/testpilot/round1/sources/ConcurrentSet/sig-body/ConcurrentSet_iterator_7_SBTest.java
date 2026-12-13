package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code iterator()} implementation of {@link ConcurrentSet}.
 */
public class ConcurrentSet_iterator_7_SBTest {

    @Test
    public void testIterator() {
        // Create a set and add a few distinct elements, including a null.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add(null);

        // Obtain an iterator and collect the elements it yields.
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The iterator must have returned exactly the three elements we added,
        // regardless of order (sets are unordered).
        assertThat(iterated, containsInAnyOrder("alpha", "beta", null));
        assertEquals(3, iterated.size());

        // Verify that the iterator's remove() works correctly.
        // Remove the element "alpha" via the iterator.
        it = set.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("alpha".equals(val)) {
                it.remove();
                break;
            }
        }

        // After removal, the set should no longer contain "alpha" but still contain the other two.
        assertFalse(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains(null));
        assertEquals(2, set.size());

        // Finally, ensure that a fresh iterator reflects the current contents.
        it = set.iterator();
        List<String> afterRemoval = new ArrayList<>();
        while (it.hasNext()) {
            afterRemoval.add(it.next());
        }
        assertThat(afterRemoval, containsInAnyOrder("beta", null));
        assertEquals(2, afterRemoval.size());
    }
}

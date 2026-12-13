package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class SealableSet_iterator_16_STest {

    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void testIterator() {
        // create a SealableSet and populate it
        SealableSet set = new SealableSet();          // raw type – SealableSet is not generic in this version
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 1. iterator must return all elements (order is not guaranteed)
        Iterator<String> it = set.iterator();
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertThat(collected, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // 2. iterator.remove() works before the set is sealed
        it = set.iterator();
        assertTrue(it.hasNext());
        String first = it.next();   // remove the element we just visited
        it.remove();
        assertFalse(set.contains(first));
        assertEquals(2, set.size());

        // 3. seal the set (if a seal method exists) and verify that remove() is now illegal
        try {
            // SealableSet provides a seal() method; use reflection to avoid compile‑time dependency
            set.getClass().getMethod("seal").invoke(set);
        } catch (NoSuchMethodException ignored) {
            // If the implementation does not expose a seal method, the test still validates iterator behavior.
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // After sealing, iterator should still traverse elements
        it = set.iterator();
        assertTrue(it.hasNext());
        it.next(); // advance to first element
        try {
            it.remove();
            fail("Expected UnsupportedOperationException after sealing");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // 4. final iteration after sealing – all remaining elements must still be present
        it = set.iterator();
        List<String> afterSeal = new ArrayList<>();
        while (it.hasNext()) {
            afterSeal.add(it.next());
        }
        // The set now contains the two elements that were not removed earlier
        assertThat(afterSeal, Matchers.containsInAnyOrder("beta", "gamma"));
    }
}

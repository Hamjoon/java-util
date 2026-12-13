package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_iterator_6_SUTest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add values that differ only by case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate, should be ignored
        set.add("Banana");  // duplicate, should be ignored

        // Verify the set contains exactly two distinct elements
        assertEquals(2, set.size());

        // Iterate over the set and collect the elements
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The iterator must return the original case of the first insertion for each key
        assertThat(iterated, Matchers.containsInAnyOrder("Apple", "banana"));

        // Verify that the iterator does NOT support remove()
        it = set.iterator();
        assertTrue(it.hasNext());
        it.next(); // advance to first element
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from iterator.remove()");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Ensure the set is unchanged after the failed remove attempt
        assertEquals(2, set.size());
        assertTrue(set.contains("Apple"));
        assertTrue(set.contains("banana"));
    }
}

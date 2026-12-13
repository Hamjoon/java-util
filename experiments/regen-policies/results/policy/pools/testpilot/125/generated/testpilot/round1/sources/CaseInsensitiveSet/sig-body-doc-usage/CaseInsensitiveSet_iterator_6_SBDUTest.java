package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

public class CaseInsensitiveSet_iterator_6_SBDUTest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add elements with varying case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate of "Apple" (case‑insensitive)
        set.add("Banana");  // duplicate of "banana"

        // The set should contain only two distinct values
        assertEquals(2, set.size());

        // Iterate over the set and collect the results
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The iterator must preserve the original case of the first inserted
        // value for each case‑insensitive key.
        assertThat(iterated, Matchers.containsInAnyOrder("Apple", "banana"));

        // Verify that the iterator does not support removal (as per typical Set iterator contract)
        it = set.iterator();
        if (it.hasNext()) {
            it.next(); // advance to first element
            try {
                it.remove();
                fail("Iterator.remove() should throw UnsupportedOperationException");
            } catch (UnsupportedOperationException expected) {
                // Expected behaviour
            }
        }
    }
}

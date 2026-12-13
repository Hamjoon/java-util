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

        // Verify that the iterator DOES support remove() and that it removes the correct element
        it = set.iterator();
        assertTrue(it.hasNext());
        String first = it.next();   // capture the element that will be removed
        it.remove();                // should remove the element returned by next()

        // After removal the set must contain only the other element
        assertEquals(1, set.size());
        assertFalse(set.contains(first));
        // The remaining element should be the one that was not removed
        String remaining = first.equals("Apple") ? "banana" : "Apple";
        assertTrue(set.contains(remaining));

        // Ensure the set is unchanged after the successful remove attempt (i.e., no extra side‑effects)
        assertEquals(1, set.size());
    }
}

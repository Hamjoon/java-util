package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

public class CaseInsensitiveSet_iterator_6_SBUTest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add values that differ only by case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate (different case)
        set.add("Banana");  // duplicate (different case)
        set.add("Cherry");

        // The set should contain only three distinct elements
        assertEquals(3, set.size());

        // Iterate over the set and collect the elements
        Iterator<String> iterator = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (iterator.hasNext()) {
            iterated.add(iterator.next());
        }

        // The iterator must return exactly the three distinct elements,
        // preserving the case of the first insertion for each key
        assertThat(iterated, containsInAnyOrder("Apple", "banana", "Cherry"));

        // Verify that the iterator supports element removal
        Iterator<String> remover = set.iterator();
        assertTrue(remover.hasNext());
        String removedElement = remover.next();
        remover.remove();               // remove the element just returned

        // After removal the set should have size 2 and no longer contain the removed element
        assertEquals(2, set.size());
        assertFalse(set.contains(removedElement));

        // The remaining elements should be the two that were not removed
        List<String> remaining = new ArrayList<>();
        for (String s : set) {
            remaining.add(s);
        }
        assertEquals(2, remaining.size());
        assertFalse(remaining.contains(removedElement));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveSet#iterator()}.
 */
public class CaseInsensitiveSet_iterator_6_SBUTest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add elements that differ only by case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Apple"));
        assertTrue(set.add("banana"));
        // Adding a duplicate with different case must not increase the size.
        assertFalse(set.add("APPLE"));
        assertEquals(2, set.size());

        // Use the iterator to collect the elements.
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The iterator should have returned exactly the two distinct elements.
        assertEquals(2, iterated.size());
        // The original case of the first insertion is preserved.
        assertTrue(iterated.contains("Apple"));
        assertTrue(iterated.contains("banana"));

        // Verify that the iterator's remove operation actually removes the element from the set.
        it = set.iterator();
        assertTrue(it.hasNext());
        String first = it.next(); // could be "Apple" or "banana"
        it.remove();               // remove the element we just visited
        assertEquals(1, set.size());
        // The set must no longer contain the removed element.
        assertFalse(set.contains(first));
        // The remaining element must still be present.
        String remaining = first.equals("Apple") ? "banana" : "Apple";
        assertTrue(set.contains(remaining));
    }
}

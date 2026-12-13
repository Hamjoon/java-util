package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_iterator_6_SUTest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add values that differ only by case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate of "Apple" (different case)
        set.add("Banana");  // duplicate of "banana"
        set.add("Cherry");

        // The set should contain only three distinct elements
        assertEquals("Set should contain 3 distinct case‑insensitive values", 3, set.size());

        // Iterate over the set and collect the values
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            String val = it.next();
            iterated.add(val);
            // Remove the element "banana" via the iterator to test iterator.remove()
            if ("banana".equals(val)) {
                it.remove();
            }
        }

        // The iterator must have returned exactly the three distinct elements
        assertEquals("Iterator should have returned 3 elements", 3, iterated.size());
        assertTrue("Iterator result should contain Apple (original case)", iterated.contains("Apple"));
        assertTrue("Iterator result should contain banana (original case)", iterated.contains("banana"));
        assertTrue("Iterator result should contain Cherry", iterated.contains("Cherry"));

        // After removal via iterator, the set must no longer contain "banana"
        assertFalse("Set should no longer contain 'banana' after iterator.remove()", set.contains("banana"));
        assertEquals("Set size should be 2 after removal", 2, set.size());

        // Verify that the iterator is exhausted and next() now throws NoSuchElementException
        try {
            it.next();
            fail("Calling next() on an exhausted iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}

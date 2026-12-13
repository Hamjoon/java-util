package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * Tests the {@code iterator()} method of {@link ConcurrentSet}.
 */
public class ConcurrentSet_iterator_7_SBUTest {

    @Test
    public void testIterator() {
        // Create a ConcurrentSet and populate it
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("A");
        set.add("B");
        set.add("C");

        // Verify that the iterator traverses all elements
        Iterator<String> it = set.iterator();
        Set<String> iterated = new HashSet<>();
        while (it.hasNext()) {
            String item = it.next();
            // The iterator should return the same type that was added
            assertNotNull(item);
            iterated.add(item);
        }
        assertEquals("Iterator should have visited exactly the elements in the set",
                set.size(), iterated.size());
        assertTrue("Iterator should have visited element \"A\"", iterated.contains("A"));
        assertTrue("Iterator should have visited element \"B\"", iterated.contains("B"));
        assertTrue("Iterator should have visited element \"C\"", iterated.contains("C"));

        // Verify that remove() works through the iterator
        Iterator<String> removeIt = set.iterator();
        assertTrue("Iterator must have at least one element to remove", removeIt.hasNext());
        String toRemove = removeIt.next();
        removeIt.remove();

        // After removal, the set should no longer contain the removed element
        assertFalse("Set should not contain the removed element", set.contains(toRemove));
        assertEquals("Set size should be decreased by one after removal", 2, set.size());

        // Ensure the remaining elements are still present
        for (String remaining : set) {
            assertTrue("Remaining element should still be in the set", 
                       remaining.equals("A") || remaining.equals("B") || remaining.equals("C"));
            assertNotEquals("Remaining element should not be the removed one", toRemove, remaining);
        }
    }
}

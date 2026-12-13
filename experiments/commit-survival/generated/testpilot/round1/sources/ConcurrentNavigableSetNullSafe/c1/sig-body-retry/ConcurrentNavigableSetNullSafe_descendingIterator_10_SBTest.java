package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_descendingIterator_10_SBTest {

    @Test
    public void testDescendingIterator() {
        // Create a backing ConcurrentSkipListSet (natural ordering)
        ConcurrentSkipListSet<String> backing = new ConcurrentSkipListSet<>();
        // Wrap it with the null‑safe wrapper
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Populate the set with distinct values
        set.add("one");
        set.add("two");
        set.add("three");

        // Obtain the descending iterator
        Iterator<String> it = set.descendingIterator();

        // Collect the elements returned by the iterator
        List<String> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }

        // Expected order is reverse of natural ordering:
        // natural order of the strings is ["one", "three", "two"]
        // therefore descending order is ["two", "three", "one"]
        List<String> expected = new ArrayList<>();
        expected.add("two");
        expected.add("three");
        expected.add("one");

        assertEquals("Iterator should return elements in descending order", expected, actual);

        // Verify that remove() works on the iterator
        // Re‑obtain iterator to test removal of the first element ("two")
        it = set.descendingIterator();
        assertTrue("Iterator should have next element", it.hasNext());
        assertEquals("First element should be 'two'", "two", it.next());
        it.remove(); // remove "two"

        // After removal, the set should no longer contain "two"
        assertFalse("Set should not contain removed element 'two'", set.contains("two"));
        // The remaining elements should be "one" and "three"
        assertTrue("Set should still contain 'one'", set.contains("one"));
        assertTrue("Set should still contain 'three'", set.contains("three"));
        // Size should be 2 now
        assertEquals("Set size should be 2 after removal", 2, set.size());
    }
}

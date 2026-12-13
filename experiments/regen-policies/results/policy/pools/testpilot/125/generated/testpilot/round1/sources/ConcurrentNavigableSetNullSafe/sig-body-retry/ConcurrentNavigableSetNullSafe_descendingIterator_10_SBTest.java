package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_descendingIterator_10_SBTest {

    @Test
    public void testDescendingIterator() {
        // Create a backing ConcurrentSkipListSet (does not accept null)
        NavigableSet<String> backing = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> nullSafeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // Populate the set via the null‑safe wrapper (so null is masked internally)
        nullSafeSet.add("a");
        nullSafeSet.add("b");
        nullSafeSet.add(null);
        nullSafeSet.add("c");

        // Verify the set contains the expected elements (including null)
        assertTrue(nullSafeSet.contains("a"));
        assertTrue(nullSafeSet.contains("b"));
        assertTrue(nullSafeSet.contains("c"));
        assertTrue(nullSafeSet.contains(null));
        assertEquals(4, nullSafeSet.size());

        // Obtain the descending iterator
        Iterator<String> descendingIt = nullSafeSet.descendingIterator();

        // Collect the elements returned by the iterator
        List<String> actual = new ArrayList<>();
        while (descendingIt.hasNext()) {
            actual.add(descendingIt.next());
        }

        // Expected order: the null‑safe wrapper treats null as the *largest* element.
        // Therefore descending order should be: null, c, b, a
        List<String> expected = new ArrayList<>();
        expected.add(null);
        expected.add("c");
        expected.add("b");
        expected.add("a");

        assertEquals("Descending iterator should return elements in reverse natural order, unmasking nulls",
                     expected, actual);

        // Test that remove() works on the iterator
        // Re‑obtain iterator, remove the first element ("null")
        descendingIt = nullSafeSet.descendingIterator();
        assertTrue(descendingIt.hasNext());
        assertNull(descendingIt.next());   // first element is null
        descendingIt.remove();

        // After removal, the set should no longer contain null
        assertFalse(nullSafeSet.contains(null));
        assertEquals(3, nullSafeSet.size());

        // Verify the remaining elements in descending order are now c, b, a
        descendingIt = nullSafeSet.descendingIterator();
        List<String> afterRemoval = new ArrayList<>();
        while (descendingIt.hasNext()) {
            afterRemoval.add(descendingIt.next());
        }
        List<String> expectedAfterRemoval = new ArrayList<>();
        expectedAfterRemoval.add("c");
        expectedAfterRemoval.add("b");
        expectedAfterRemoval.add("a");
        assertEquals(expectedAfterRemoval, afterRemoval);
    }
}

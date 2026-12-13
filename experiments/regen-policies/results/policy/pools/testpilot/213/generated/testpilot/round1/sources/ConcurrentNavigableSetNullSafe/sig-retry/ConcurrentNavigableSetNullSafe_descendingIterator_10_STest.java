package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.NavigableSet;
import java.util.Collection;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_descendingIterator_10_STest {

    @Test
    public void testDescendingIterator() {
        // ----- Test with a non‑null underlying set -----
        NavigableSet<Integer> backingSet = new ConcurrentSkipListSet<>();
        backingSet.add(1);
        backingSet.add(2);
        backingSet.add(3);

        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backingSet);
        Iterator<Integer> descendingIt = safeSet.descendingIterator();

        List<Integer> descendingElements = new ArrayList<>();
        while (descendingIt.hasNext()) {
            descendingElements.add(descendingIt.next());
        }

        // Expect reverse order: 3, 2, 1
        assertEquals("Descending iterator should return elements in reverse order",
                     List.of(3, 2, 1), descendingElements);

        // ----- Test with a null underlying set (null‑safe behavior) -----
        // Cast null to Collection<Integer> to disambiguate the constructor call
        ConcurrentNavigableSetNullSafe<Integer> nullSafeSet =
                new ConcurrentNavigableSetNullSafe<>((Collection<Integer>) null);
        Iterator<Integer> nullDescendingIt = nullSafeSet.descendingIterator();

        // The iterator should be empty and must not throw any exception
        assertFalse("Iterator from a null‑backed set should have no elements", nullDescendingIt.hasNext());
        // Calling next() when hasNext() is false should throw NoSuchElementException
        try {
            nullDescendingIt.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (java.util.NoSuchElementException expected) {
            // expected path
        }
    }
}

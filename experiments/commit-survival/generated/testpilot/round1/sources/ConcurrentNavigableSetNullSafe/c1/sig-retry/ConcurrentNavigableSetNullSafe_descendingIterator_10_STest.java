package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#descendingIterator()}.
 *
 * The {@code ConcurrentNavigableSetNullSafe} treats {@code null} as the
 * smallest possible element.  Consequently, when iterating in descending
 * order the {@code null} element appears first, followed by the remaining
 * elements in reverse natural order.
 */
public class ConcurrentNavigableSetNullSafe_descendingIterator_10_STest {

    @Test
    public void testDescendingIterator() {
        // Create a backing ConcurrentSkipListSet (does not accept nulls)
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // Populate the set – include a null element to verify null‑handling
        safeSet.add(1);
        safeSet.add(2);
        safeSet.add(null);
        safeSet.add(3);

        // Obtain the descending iterator
        Iterator<Integer> it = safeSet.descendingIterator();

        // Collect the elements produced by the iterator
        List<Integer> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Expected order: null first (smallest element) then highest to lowest
        List<Integer> expected = new ArrayList<>();
        expected.add(null);
        expected.add(3);
        expected.add(2);
        expected.add(1);

        assertEquals("Descending iterator should return null first, then elements in reverse order",
                     expected, result);
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#descendingIterator()}.
 */
public class ConcurrentNavigableSetNullSafe_descendingIterator_10_SBTest {

    @Test
    public void testDescendingIterator() {
        // Create a real NavigableSet that does NOT allow nulls.
        NavigableSet<String> backingSet = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<String> nullSafeSet = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Populate the set – include a null element to verify unmasking.
        nullSafeSet.add("alpha");
        nullSafeSet.add("beta");
        nullSafeSet.add(null);   // the wrapper should mask this internally

        // Obtain the descending iterator.
        Iterator<String> descending = nullSafeSet.descendingIterator();

        // Collect the elements returned by the iterator.
        List<String> result = new ArrayList<>();
        while (descending.hasNext()) {
            result.add(descending.next());
        }

        // Expected order: reverse of natural ordering, with null last.
        // Natural order (null is treated as the smallest element by the wrapper) -> [null, "alpha", "beta"]
        // Descending order -> ["beta", "alpha", null]
        List<String> expected = new ArrayList<>();
        expected.add("beta");
        expected.add("alpha");
        expected.add(null);

        assertEquals("Descending iterator should return elements in reverse order, unmasking nulls", expected, result);

        // Verify that the iterator's remove() works correctly.
        // Re‑obtain iterator, advance to "alpha" and remove it.
        descending = nullSafeSet.descendingIterator();
        while (descending.hasNext()) {
            String val = descending.next();
            if ("alpha".equals(val)) {
                descending.remove();
                break;
            }
        }

        // After removal, the set should no longer contain "alpha".
        assertFalse("Set should not contain 'alpha' after removal via iterator", nullSafeSet.contains("alpha"));
        // The remaining elements should be "beta" and null.
        List<String> afterRemoval = new ArrayList<>();
        for (String s : nullSafeSet) {
            afterRemoval.add(s);
        }
        List<String> expectedAfterRemoval = new ArrayList<>();
        expectedAfterRemoval.add(null);
        expectedAfterRemoval.add("beta");
        assertThat("Remaining elements should be null and 'beta' (natural order)", afterRemoval, org.hamcrest.Matchers.containsInAnyOrder(null, "beta"));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Comparator;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code comparator()} method of {@link ConcurrentNavigableMapNullSafe}.
 */
public class ConcurrentNavigableMapNullSafe_comparator_3_SBTest {

    @Test
    public void testComparator() {
        // Create a distinct comparator (reverse order) for Strings
        Comparator<String> reverseComparator = Comparator.reverseOrder();

        // Build an original ConcurrentNavigableMap with the custom comparator
        ConcurrentSkipListMap<String, Integer> originalMap = new ConcurrentSkipListMap<>(reverseComparator);

        // Wrap the original map with the null‑safe wrapper, specifying the generic types explicitly
        ConcurrentNavigableMapNullSafe<String, Integer> wrapper =
                new ConcurrentNavigableMapNullSafe<String, Integer>(originalMap);

        // The wrapper should expose the same comparator instance
        assertSame("The comparator returned by the wrapper should be the original comparator",
                reverseComparator, wrapper.comparator());

        // Additionally, verify that the comparator behaves as expected through the wrapper
        int comparisonResult = wrapper.comparator().compare("b", "a");
        assertTrue("Reverse comparator should order \"b\" before \"a\" (negative natural order)",
                comparisonResult < 0);
    }
}

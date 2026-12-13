package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#comparator()}.
 */
public class ConcurrentNavigableMapNullSafe_comparator_3_STest {

    @Test
    public void testComparator() {
        // ----- 1. Natural ordering (no explicit comparator) -----
        ConcurrentSkipListMap<String, Integer> naturalMap = new ConcurrentSkipListMap<>();
        // Explicitly specify the generic arguments to help the compiler infer the types.
        ConcurrentNavigableMapNullSafe<String, Integer> naturalWrapper =
                new ConcurrentNavigableMapNullSafe<String, Integer>(naturalMap);

        // For a map that relies on natural ordering the comparator should be null.
        assertNull("Comparator should be null when the underlying map uses natural ordering",
                naturalWrapper.comparator());

        // ----- 2. Custom comparator (reverse order) -----
        Comparator<String> reverseComparator = Comparator.reverseOrder();
        ConcurrentSkipListMap<String, Integer> customMap = new ConcurrentSkipListMap<>(reverseComparator);
        // Explicitly specify the generic arguments here as well.
        ConcurrentNavigableMapNullSafe<String, Integer> customWrapper =
                new ConcurrentNavigableMapNullSafe<String, Integer>(customMap);

        // The wrapper must expose the same comparator that the underlying map was created with.
        Comparator<? super String> exposed = customWrapper.comparator();
        assertNotNull("Comparator should not be null when a custom comparator is supplied", exposed);
        assertSame("The exposed comparator should be the same instance supplied to the map",
                reverseComparator, exposed);

        // Verify the comparator's behaviour: reverse order means "a" > "b".
        assertTrue("Comparator should order keys in reverse (\"a\" > \"b\")",
                exposed.compare("a", "b") > 0);
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Comparator;
import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#comparator()}.
 */
public class ConcurrentNavigableSetNullSafe_comparator_1_STest {

    @Test
    public void testComparator() {
        // 1. Natural ordering – the underlying TreeSet has no explicit comparator,
        //    so the wrapper should return {@code null}.
        ConcurrentNavigableSetNullSafe<Integer> naturalSet =
                new ConcurrentNavigableSetNullSafe<>(new TreeSet<Integer>());
        assertNull("Comparator should be null for natural ordering", naturalSet.comparator());

        // 2. Custom comparator – the underlying TreeSet is created with a case‑insensitive
        //    comparator. The wrapper must expose a non‑null comparator that orders elements
        //    according to the supplied logic (it does not have to be the exact same instance).
        Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
        ConcurrentNavigableSetNullSafe<String> customSet =
                new ConcurrentNavigableSetNullSafe<>(new TreeSet<String>(caseInsensitive));

        // Verify that the wrapper returns a comparator (it may be a wrapper around the original).
        assertNotNull("Comparator should not be null when the underlying set has a custom comparator",
                customSet.comparator());

        // The comparator should behave like the case‑insensitive comparator.
        // We test this by comparing two strings that differ only in case.
        assertEquals("Comparator should treat 'Apple' and 'apple' as equal",
                0, customSet.comparator().compare("Apple", "apple"));

        // Additionally, ensure that the comparator actually orders elements as expected.
        // Insert values with differing case and verify the set respects the comparator.
        customSet.add("Apple");
        customSet.add("apple");
        // Because the comparator is case‑insensitive, the set should contain only one element.
        assertEquals("Set should contain a single element when using case‑insensitive comparator",
                1, customSet.size());
        assertTrue("The element should be present regardless of case",
                customSet.contains("Apple"));
    }
}

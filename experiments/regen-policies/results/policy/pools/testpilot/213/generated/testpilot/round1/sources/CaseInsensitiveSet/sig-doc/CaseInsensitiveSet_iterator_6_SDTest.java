package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code iterator()} method of {@link CaseInsensitiveSet}.
 * The iterator must return the elements in the set preserving the original
 * case of the strings that were first added, even though the set performs
 * case‑insensitive comparisons.
 */
public class CaseInsensitiveSet_iterator_6_SDTest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate, different case – should be ignored
        set.add("Banana");  // duplicate, different case – should be ignored
        set.add("Cherry");

        // Expected elements: the first occurrence of each case‑insensitive value,
        // preserving the original case and insertion order.
        List<String> expected = new ArrayList<>();
        expected.add("Apple");
        expected.add("banana");
        expected.add("Cherry");

        // Obtain the iterator and collect its output.
        Iterator<String> it = set.iterator();
        List<String> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }

        // Verify size matches.
        assertEquals("Iterator should return exactly three elements", expected.size(), actual.size());

        // Verify order and case preservation.
        assertEquals("Iterator should preserve insertion order and original case", expected, actual);
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Iterator;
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
        // Arrange: create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        // Adding a duplicate with different case should not create a new entry.
        set.add("APPLE");

        // Act: obtain an iterator and collect the elements it yields.
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // Assert: the iterator should contain exactly the originally‑cased elements,
        // in insertion order of the first occurrence.
        assertEquals("Iterator should return exactly two elements", 2, iterated.size());
        assertThat(iterated, Matchers.contains("Apple", "banana"));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for the {@link CompactSet#builder()} fluent API.
 */
public class CompactSet_builder_18_SBUTest {

    @Test
    public void testBuilder() {
        // -----------------------------------------------------------------
        // 1. Build a case‑insensitive, sorted CompactSet and verify its
        //    behaviour (duplicate elements are ignored and iteration is
        //    sorted ignoring case).
        // -----------------------------------------------------------------
        CompactSet<String> ciSorted = CompactSet.<String>builder()
                .caseSensitive(false)   // case‑insensitive keys
                .sortedOrder()           // natural sorted order
                .compactSize(5)          // custom transition threshold
                .build();

        assertNotNull("Builder should produce a non‑null CompactSet", ciSorted);

        // add elements – "apple" and "APPLE" should be considered equal
        ciSorted.add("apple");
        ciSorted.add("Banana");
        ciSorted.add("APPLE");   // duplicate, different case

        assertEquals("Case‑insensitive set should contain 2 distinct elements", 2, ciSorted.size());

        // verify sorted (case‑insensitive) iteration order
        Iterator<String> it = ciSorted.iterator();
        assertEquals("First element should be the lower‑cased 'apple'", "apple", it.next());
        assertEquals("Second element should be 'Banana'", "Banana", it.next());
        assertFalse("No more elements expected", it.hasNext());

        // -----------------------------------------------------------------
        // 2. Build an insertion‑ordered CompactSet and verify that iteration
        //    follows the order of insertion.
        // -----------------------------------------------------------------
        CompactSet<String> insertion = CompactSet.<String>builder()
                .insertionOrder()   // preserve insertion order
                .build();

        assertNotNull("Builder should produce a non‑null CompactSet for insertion order", insertion);

        insertion.add("first");
        insertion.add("second");
        insertion.add("third");

        // collect iteration order into a list
        List<String> iterationOrder = new ArrayList<>();
        insertion.forEach(iterationOrder::add);

        // assert that the order matches the insertion order
        assertThat("Iteration order must follow insertion order",
                iterationOrder, Matchers.contains("first", "second", "third"));
    }
}

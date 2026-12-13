package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#addAll(java.util.Collection)}.
 */
public class ConcurrentList_addAll_15_SUTest {

    @Test
    public void testAddAll() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // 1. Adding a non‑empty collection should return true and preserve order
        List<String> firstBatch = Arrays.asList("alpha", "beta", "gamma");
        boolean changed = list.addAll(firstBatch);
        assertTrue("addAll should report a change when elements are added", changed);
        assertEquals("List size should reflect added elements", 3, list.size());
        assertThat("Elements must be in the same order as the source collection",
                list, Matchers.contains("alpha", "beta", "gamma"));

        // 2. Adding an empty collection must return false and leave the list unchanged
        boolean changedEmpty = list.addAll(Collections.emptyList());
        assertFalse("addAll should report no change when the collection is empty", changedEmpty);
        assertEquals("List size must remain unchanged after adding empty collection", 3, list.size());

        // 3. Adding a collection that contains null values should succeed and keep nulls in order
        List<String> withNull = Arrays.asList("delta", null, "epsilon");
        boolean changedWithNull = list.addAll(withNull);
        assertTrue("addAll should report a change when elements (including null) are added", changedWithNull);
        assertEquals("List size should account for the newly added elements", 6, list.size());
        assertThat("List must contain the new elements in order, preserving null",
                list, Matchers.contains("alpha", "beta", "gamma", "delta", null, "epsilon"));

        // 4. Passing a null collection must throw NullPointerException
        try {
            list.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}

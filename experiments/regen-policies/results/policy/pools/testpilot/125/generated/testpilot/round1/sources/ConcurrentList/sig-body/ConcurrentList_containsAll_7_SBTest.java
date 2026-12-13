package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#containsAll(java.util.Collection)}.
 */
public class ConcurrentList_containsAll_7_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: create a list with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Act & Assert: various scenarios

        // 1. Sub‑set of elements – should be true
        List<String> subset = Arrays.asList("a", "b");
        assertTrue("List should contain all elements of the subset", list.containsAll(subset));

        // 2. Exact match – should be true
        List<String> fullSet = Arrays.asList("a", "b", "c");
        assertTrue("List should contain all elements of the full set", list.containsAll(fullSet));

        // 3. Missing element – should be false
        List<String> missing = Arrays.asList("a", "d");
        assertFalse("List should not contain all elements when one is missing", list.containsAll(missing));

        // 4. Empty collection – per contract should be true
        assertTrue("List should contain all elements of an empty collection", list.containsAll(Collections.emptyList()));

        // 5. Null collection – should throw NullPointerException
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when passing null collection");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}

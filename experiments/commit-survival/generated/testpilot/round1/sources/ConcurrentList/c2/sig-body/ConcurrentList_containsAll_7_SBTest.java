package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

public class ConcurrentList_containsAll_7_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: create a list with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Act & Assert: various scenarios for containsAll

        // 1. Sub‑set of elements – should be true
        assertTrue("List should contain all of [a, b]",
                list.containsAll(Arrays.asList("a", "b")));

        // 2. Exact match – should be true
        assertTrue("List should contain all of [a, b, c]",
                list.containsAll(Arrays.asList("a", "b", "c")));

        // 3. Missing element – should be false
        assertFalse("List should not contain all of [a, d]",
                list.containsAll(Arrays.asList("a", "d")));

        // 4. Empty collection – per contract should be true
        assertTrue("List should contain all of an empty collection",
                list.containsAll(Collections.emptyList()));

        // 5. Null collection – should throw NullPointerException
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}

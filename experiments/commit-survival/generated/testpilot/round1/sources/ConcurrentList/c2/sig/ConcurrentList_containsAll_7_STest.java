package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

public class ConcurrentList_containsAll_7_STest {

    @Test
    public void testContainsAll() {
        // Arrange: create a list with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Act & Assert: containsAll should return true when all elements are present
        assertTrue("List should contain all of [a, b]", list.containsAll(Arrays.asList("a", "b")));

        // Act & Assert: containsAll should return false when any element is missing
        assertFalse("List should not contain element 'd'", list.containsAll(Arrays.asList("a", "d")));

        // Act & Assert: an empty collection is always considered contained
        assertTrue("List should contain all of an empty collection", list.containsAll(Collections.emptyList()));

        // Act & Assert: duplicates in the argument collection do not affect the result
        assertTrue("List should contain all of [a, a, b] despite duplicates", list.containsAll(Arrays.asList("a", "a", "b")));

        // Act & Assert: passing null should throw NullPointerException
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}

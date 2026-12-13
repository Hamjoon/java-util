package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentList_containsAll_7_STest {

    @Test
    public void testContainsAll() {
        // Prepare a ConcurrentList with a few elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // 1. Sub‑set collection – should be true
        List<String> subset = Arrays.asList("a", "c");
        assertTrue("list should contain all elements of subset", list.containsAll(subset));

        // 2. Collection with a missing element – should be false
        List<String> notSubset = Arrays.asList("a", "d");
        assertFalse("list should not contain all elements of notSubset", list.containsAll(notSubset));

        // 3. Collection equal to the list – should be true
        List<String> equal = Arrays.asList("a", "b", "c");
        assertTrue("list should contain all elements of equal", list.containsAll(equal));

        // 4. Empty collection – per contract should return true
        List<String> empty = Collections.emptyList();
        assertTrue("list should contain all elements of an empty collection", list.containsAll(empty));

        // 5. Null collection – should throw NullPointerException
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException ignored) {
            // expected
        }

        // 6. Collection containing null when list does not contain null – should be false
        List<String> containsNull = Arrays.asList((String) null);
        assertFalse("list does not contain null, so containsAll(null) should be false", list.containsAll(containsNull));

        // 7. Add null to the list and verify containsAll now returns true
        list.add(null);
        assertTrue("list now contains null, so containsAll(null) should be true", list.containsAll(containsNull));
    }
}

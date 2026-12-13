package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentSet_containsAll_10_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: create a set with known elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // Act & Assert: subset should be reported as contained
        List<Integer> subset = Arrays.asList(1, 2);
        assertTrue("Set should contain all elements of the subset", set.containsAll(subset));

        // Act & Assert: superset (contains an element not in the set) should return false
        List<Integer> superset = Arrays.asList(1, 4);
        assertFalse("Set should not contain all elements of the superset", set.containsAll(superset));

        // Act & Assert: empty collection is always contained
        List<Integer> empty = Collections.emptyList();
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(empty));

        // Act & Assert: passing null should throw NullPointerException
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when passing null collection");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}

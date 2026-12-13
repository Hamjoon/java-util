package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConcurrentSet#containsAll(java.util.Collection)}.
 */
public class ConcurrentSet_containsAll_10_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: a set with three distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act & Assert: a collection that is a subset of the set should return true
        List<String> subset = Arrays.asList("alpha", "beta");
        assertTrue("Set should contain all elements of the subset", set.containsAll(subset));

        // Act & Assert: a collection that contains an element not present in the set should return false
        List<String> notSubset = Arrays.asList("alpha", "delta");
        assertFalse("Set should not contain all elements when a missing element is present", set.containsAll(notSubset));

        // Act & Assert: an empty collection is always considered contained
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(Collections.emptyList()));

        // Act & Assert: collection with duplicate entries that are all present should still return true
        List<String> duplicates = Arrays.asList("beta", "beta", "gamma");
        assertTrue("Set should contain all elements even when collection has duplicates", set.containsAll(duplicates));
    }
}

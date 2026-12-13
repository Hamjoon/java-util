package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSet_containsAll_7_STest {

    @Test
    public void testContainsAll() {
        // Arrange: create a CompactSet with a few elements
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        // Act & Assert: a collection that is a subset of the set
        List<String> subset = Arrays.asList("a", "c");
        assertTrue("Set should contain all elements of the subset", set.containsAll(subset));

        // Act & Assert: a collection that contains an element not present in the set
        List<String> notSubset = Arrays.asList("a", "d");
        assertFalse("Set should not contain all elements when an unknown element is present", set.containsAll(notSubset));

        // Act & Assert: an empty collection should always be considered contained
        List<String> empty = Collections.emptyList();
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(empty));

        // Act & Assert: passing null should throw NullPointerException (consistent with java.util.Collection contract)
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentList_containsAll_7_STest {

    @Test
    public void testContainsAll() {
        // Prepare a ConcurrentList with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // 1. containsAll should return true when the collection is a subset of the list
        Collection<String> subset = Arrays.asList("alpha", "gamma");
        assertTrue("List should contain all elements of the subset", list.containsAll(subset));

        // 2. containsAll should return false when the collection contains an element not present in the list
        Collection<String> notSubset = Arrays.asList("alpha", "delta");
        assertFalse("List should not contain all elements when a missing element is present", list.containsAll(notSubset));

        // 3. containsAll should return true for an empty collection (vacuously true)
        Collection<String> empty = Collections.emptyList();
        assertTrue("List should contain all elements of an empty collection", list.containsAll(empty));

        // 4. containsAll should throw NullPointerException when the argument collection is null
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}

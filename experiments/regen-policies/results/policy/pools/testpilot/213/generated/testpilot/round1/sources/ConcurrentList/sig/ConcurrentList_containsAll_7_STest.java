package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentList_containsAll_7_STest {

    @Test
    public void testContainsAll() {
        // Prepare a ConcurrentList with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // 1. Sub‑set collection – should return true
        Collection<Integer> subset = Arrays.asList(1, 2);
        assertTrue("List should contain all elements of the subset collection", list.containsAll(subset));

        // 2. Collection containing a missing element – should return false
        Collection<Integer> containsMissing = Arrays.asList(2, 4);
        assertFalse("List should not contain element 4", list.containsAll(containsMissing));

        // 3. Empty collection – per Collection contract, should return true
        Collection<Integer> empty = Collections.emptyList();
        assertTrue("List should contain all elements of an empty collection", list.containsAll(empty));

        // 4. Collection with duplicate entries – should still return true
        Collection<Integer> duplicates = Arrays.asList(1, 1, 2);
        assertTrue("List should contain all elements even when duplicates are present", list.containsAll(duplicates));

        // 5. Null argument – should throw NullPointerException
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}

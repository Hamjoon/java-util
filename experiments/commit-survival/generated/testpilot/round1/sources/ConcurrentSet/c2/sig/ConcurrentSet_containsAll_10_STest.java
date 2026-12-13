package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

public class ConcurrentSet_containsAll_10_STest {

    @Test
    public void testContainsAll() {
        // Arrange: create a ConcurrentSet with a known set of elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // Act & Assert: collection that is a proper subset of the set
        assertTrue("Set should contain all elements of the subset [1,2]",
                set.containsAll(Arrays.asList(1, 2)));

        // Act & Assert: collection that contains an element not present in the set
        assertFalse("Set should not contain all elements when collection has a missing element [1,4]",
                set.containsAll(Arrays.asList(1, 4)));

        // Act & Assert: empty collection should always return true
        assertTrue("Set should contain all elements of an empty collection",
                set.containsAll(Collections.emptyList()));

        // Act & Assert: collection with duplicate elements that are all present
        assertTrue("Set should contain all elements even if collection has duplicates [2,2,3]",
                set.containsAll(Arrays.asList(2, 2, 3)));

        // Act & Assert: collection that exactly matches the set's contents
        assertTrue("Set should contain all elements when collection matches the set [1,2,3]",
                set.containsAll(Arrays.asList(1, 2, 3)));
    }
}

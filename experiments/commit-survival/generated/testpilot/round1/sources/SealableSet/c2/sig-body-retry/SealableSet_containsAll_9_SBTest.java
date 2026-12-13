package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableSet_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: create a SealableSet and populate it
        SealableSet<String> set = new SealableSet<String>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");

        // Act & Assert: verify containsAll for various scenarios

        // 1. Subset – all elements are present
        assertTrue("Set should contain all elements of the subset",
                set.containsAll(Arrays.asList("apple", "banana")));

        // 2. Superset – includes an element not present in the set
        assertFalse("Set should not contain an element that was never added",
                set.containsAll(Arrays.asList("apple", "date")));

        // 3. Empty collection – should always return true
        assertTrue("Set should contain all elements of an empty collection",
                set.containsAll(Collections.emptyList()));

        // 4. Collection containing null – set does not contain null, should be false
        assertFalse("Set should not contain null when null was never added",
                set.containsAll(Collections.singletonList(null)));
    }
}

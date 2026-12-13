package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Arrays;
import java.util.Collections;

public class ConcurrentSet_addAll_13_SBTest {

    @Test
    public void testAddAll() {
        // 1. Adding an empty collection should return false and leave the set unchanged.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        List<String> empty = Collections.emptyList();
        boolean resultEmpty = set.addAll(empty);
        assertFalse("addAll on empty collection should return false", resultEmpty);
        assertTrue("Set should remain empty after adding empty collection", set.isEmpty());

        // 2. Add initial elements to the set.
        set.add("a");
        set.add("b");
        assertEquals("Set should contain two elements", 2, set.size());

        // 3. addAll with a mix of new and duplicate elements.
        List<String> mixed = Arrays.asList("c", "a"); // "c" is new, "a" is duplicate
        boolean resultMixed = set.addAll(mixed);
        assertTrue("addAll should return true when at least one new element is added", resultMixed);
        assertEquals("Set should now contain three distinct elements", 3, set.size());
        assertTrue("Set should contain 'c' after addAll", set.contains("c"));
        assertTrue("Set should still contain original element 'a'", set.contains("a"));
        assertTrue("Set should still contain original element 'b'", set.contains("b"));

        // 4. addAll with only existing elements should return false and not modify the set.
        List<String> duplicatesOnly = Arrays.asList("a", "b");
        boolean resultDupOnly = set.addAll(duplicatesOnly);
        assertFalse("addAll should return false when no new elements are added", resultDupOnly);
        assertEquals("Set size should remain unchanged when adding only duplicates", 3, set.size());
    }
}

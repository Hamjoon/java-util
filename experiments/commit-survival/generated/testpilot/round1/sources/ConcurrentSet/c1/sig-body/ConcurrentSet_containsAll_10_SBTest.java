package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_containsAll_10_SBTest {

    @Test
    public void testContainsAll() {
        // Prepare a ConcurrentSet with a few elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // 1. Collection fully contained in the set → should return true
        List<Integer> subset = Arrays.asList(1, 2);
        assertTrue("Set should contain all elements of subset", set.containsAll(subset));

        // 2. Collection with an element not present in the set → should return false
        List<Integer> superset = Arrays.asList(1, 4);
        assertFalse("Set should not contain element 4", set.containsAll(superset));

        // 3. Empty collection → by contract should always return true
        List<Integer> empty = Collections.emptyList();
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(empty));

        // 4. Collection that is exactly the same as the set → should return true
        ConcurrentSet<Integer> identical = new ConcurrentSet<>();
        identical.addAll(set);
        assertTrue("Set should contain all elements of an identical set", set.containsAll(identical));

        // 5. Collection containing duplicate elements → should still return true if all distinct values are present
        List<Integer> duplicates = Arrays.asList(2, 2, 3);
        assertTrue("Set should contain all elements even when collection has duplicates", set.containsAll(duplicates));
    }
}

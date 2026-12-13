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
        // Prepare a set with a few elements, including a null value later
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // 1. A collection that is a proper subset – should return true
        List<Integer> subset = Arrays.asList(1, 2);
        assertTrue("set should contain all elements of subset", set.containsAll(subset));

        // 2. A collection that contains an element not present in the set – should return false
        List<Integer> notSubset = Arrays.asList(1, 4);
        assertFalse("set should not contain all elements of notSubset", set.containsAll(notSubset));

        // 3. An empty collection – per contract, containsAll should return true
        assertTrue("set should contain all elements of an empty collection", set.containsAll(Collections.emptyList()));

        // 4. Verify behavior with null elements
        //    a) collection contains null but set does not – should be false
        List<Integer> containsNull = Collections.singletonList(null);
        assertFalse("set does not contain null, so containsAll(null) should be false", set.containsAll(containsNull));

        //    b) after adding null to the set, containsAll should succeed
        set.add(null);
        assertTrue("set now contains null, so containsAll(null) should be true", set.containsAll(containsNull));
    }
}

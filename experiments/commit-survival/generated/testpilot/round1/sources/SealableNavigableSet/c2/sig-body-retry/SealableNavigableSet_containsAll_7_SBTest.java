package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableNavigableSet_containsAll_7_SBTest {

    @Test
    public void testContainsAll() {
        // Create a SealableNavigableSet and populate it with known values
        // SealableNavigableSet is not generic in this version, so we use the raw type.
        SealableNavigableSet set = new SealableNavigableSet();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // 1. A collection that is a subset of the set should return true
        assertTrue("The set should contain all elements of the subset [1,3,5]",
                set.containsAll(Arrays.asList(1, 3, 5)));

        // 2. A collection that contains an element not present in the set should return false
        assertFalse("The set should not contain element 6, thus containsAll should be false",
                set.containsAll(Arrays.asList(1, 6)));

        // 3. An empty collection should always be considered contained
        assertTrue("The set should contain all elements of an empty collection",
                set.containsAll(Collections.emptyList()));
    }
}

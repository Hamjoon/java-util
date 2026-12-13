package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableNavigableSet_containsAll_7_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: create a SealableNavigableSet backed by a TreeSet and populate it
        NavigableSet<Integer> backing = new TreeSet<>();
        // Explicitly specify the generic type argument to help the compiler infer the constructor type
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);
        set.addAll(Arrays.asList(1, 2, 3));

        // Act & Assert: collection that is a subset should return true
        Collection<Integer> subset = Arrays.asList(1, 2);
        assertTrue("Set should contain all elements of the subset", set.containsAll(subset));

        // Act & Assert: collection that is not a subset should return false
        Collection<Integer> notSubset = Arrays.asList(1, 4);
        assertFalse("Set should not contain all elements of the non‑subset", set.containsAll(notSubset));

        // Act & Assert: empty collection is always contained
        Collection<Integer> empty = Collections.emptyList();
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(empty));

        // Act & Assert: passing null should throw NullPointerException (as per Set contract)
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}

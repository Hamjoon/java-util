package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@link CompactSet#equals(Object)} implementation.
 */
public class CompactSet_equals_14_SUTest {

    @Test
    public void testEquals() {
        // Create two CompactSet instances with the same elements in different insertion order
        CompactSet<Integer> cs1 = new CompactSet<>();
        cs1.add(1);
        cs1.add(2);
        cs1.add(3);

        CompactSet<Integer> cs2 = new CompactSet<>();
        cs2.add(3);
        cs2.add(2);
        cs2.add(1);

        // Equality should be true regardless of order
        assertTrue(cs1.equals(cs2));
        assertTrue(cs2.equals(cs1));

        // Equality with a standard Set implementation (HashSet) that contains the same elements
        Set<Integer> hashSet = new HashSet<>();
        hashSet.add(1);
        hashSet.add(2);
        hashSet.add(3);
        assertTrue(cs1.equals(hashSet));

        // Different element composition must yield false
        CompactSet<Integer> cs3 = new CompactSet<>();
        cs3.add(1);
        cs3.add(2);
        assertFalse(cs1.equals(cs3));

        // Comparing with null must return false
        assertFalse(cs1.equals(null));

        // Comparing with an object of an unrelated type must return false
        assertFalse(cs1.equals("not a set"));
    }
}

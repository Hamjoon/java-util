package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#hashCode()}.
 */
public class ConcurrentList_hashCode_2_SBUTest {

    @Test
    public void testHashCode() {
        // Create a mutable list for the initial elements (Arrays.asList returns an immutable list)
        List<Integer> initial = new ArrayList<>(Arrays.asList(1, 2, 3));
        ConcurrentList<Integer> clist = new ConcurrentList<>(initial);

        // The hash code should match the underlying list's hash code
        int expectedHash = initial.hashCode();
        assertEquals("Hash code should equal underlying list's hash code", expectedHash, clist.hashCode());

        // Repeated calls without modification must return the same value
        assertEquals("Hash code must be stable across calls", expectedHash, clist.hashCode());

        // Modify the list and verify that the hash code changes accordingly
        clist.add(4);
        List<Integer> afterAdd = Arrays.asList(1, 2, 3, 4);
        int newExpectedHash = afterAdd.hashCode();
        assertEquals("Hash code should reflect added element", newExpectedHash, clist.hashCode());

        // Remove an element and verify hash code updates again
        clist.remove(Integer.valueOf(2));
        List<Integer> afterRemove = Arrays.asList(1, 3, 4);
        int removedExpectedHash = afterRemove.hashCode();
        assertEquals("Hash code should reflect removed element", removedExpectedHash, clist.hashCode());
    }
}

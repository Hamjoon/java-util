package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code hashCode()} implementation of {@link ConcurrentList}.
 * The implementation delegates to a read‑only operation that returns the
 * hash code of the underlying list, so the contract should match that of a
 * regular {@link java.util.List}.
 */
public class ConcurrentList_hashCode_2_SBUTest {

    @Test
    public void testHashCode() {
        // Create a ConcurrentList and populate it with a known sequence.
        ConcurrentList<Integer> concurrentList = new ConcurrentList<>();
        concurrentList.add(1);
        concurrentList.add(2);
        concurrentList.add(3);

        // Expected hash code is the same as a normal List with the same elements.
        List<Integer> reference = Arrays.asList(1, 2, 3);
        int expectedHash = reference.hashCode();

        // Verify that the hash code matches the reference list.
        assertEquals("Hash code should match that of a regular List with identical contents",
                expectedHash, concurrentList.hashCode());

        // Hash code must be stable when the list is not modified.
        int secondCallHash = concurrentList.hashCode();
        assertEquals("Hash code should be stable across multiple calls without modification",
                expectedHash, secondCallHash);

        // Modify the list and ensure the hash code changes accordingly.
        concurrentList.add(4);
        List<Integer> updatedReference = Arrays.asList(1, 2, 3, 4);
        int updatedExpectedHash = updatedReference.hashCode();

        assertEquals("Hash code should reflect the new state after modification",
                updatedExpectedHash, concurrentList.hashCode());

        // Verify that a ConcurrentList containing null elements follows the same contract.
        concurrentList.add(null);
        List<Integer> nullReference = Arrays.asList(1, 2, 3, 4, null);
        int nullExpectedHash = nullReference.hashCode();

        assertEquals("Hash code must handle null elements consistently with java.util.List",
                nullExpectedHash, concurrentList.hashCode());
    }
}

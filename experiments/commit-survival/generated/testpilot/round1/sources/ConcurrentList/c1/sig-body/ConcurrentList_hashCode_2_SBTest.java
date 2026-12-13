package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code hashCode()} implementation of {@link ConcurrentList}.
 * The method delegates to a read‑only operation that returns the hash code of the
 * underlying list, so the result must be identical to the hash code of a standard
 * {@link java.util.ArrayList} (or any other {@link List}) containing the same elements.
 */
public class ConcurrentList_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Arrange: create a ConcurrentList and populate it with known data
        ConcurrentList<Integer> concurrentList = new ConcurrentList<>();
        concurrentList.add(1);
        concurrentList.add(2);
        concurrentList.add(3);

        // Act: obtain the hash code from the ConcurrentList
        int concurrentHash = concurrentList.hashCode();

        // Build an ordinary List with the same contents to compute the expected hash code
        List<Integer> referenceList = Arrays.asList(1, 2, 3);
        int expectedHash = referenceList.hashCode();

        // Assert: the hash codes must be equal
        assertEquals("Hash code should match that of a regular List with identical elements",
                     expectedHash, concurrentHash);

        // Modify the list and verify that the hash code changes accordingly
        concurrentList.add(4);
        int newConcurrentHash = concurrentList.hashCode();
        List<Integer> newReferenceList = Arrays.asList(1, 2, 3, 4);
        int newExpectedHash = newReferenceList.hashCode();

        assertEquals("Hash code should reflect the updated contents of the list",
                     newExpectedHash, newConcurrentHash);
        assertNotEquals("Hash code must change after the list is modified",
                        concurrentHash, newConcurrentHash);
    }
}

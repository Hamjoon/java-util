package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code hashCode()} implementation of {@link ConcurrentList}.
 * The implementation simply forwards to the underlying list's {@code hashCode()},
 * so the test verifies that the returned value matches the hash code of an
 * equivalent standard {@link java.util.List} and that it updates correctly after
 * mutations.
 */
public class ConcurrentList_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Create a ConcurrentList and populate it.
        ConcurrentList<Integer> concurrentList = new ConcurrentList<>();
        concurrentList.add(10);
        concurrentList.add(20);
        concurrentList.add(30);

        // Build a regular List with the same elements to serve as the expected reference.
        List<Integer> reference = new ArrayList<>(Arrays.asList(10, 20, 30));

        // The hash codes should be identical.
        assertEquals("Hash code should match the underlying list's hash code",
                     reference.hashCode(),
                     concurrentList.hashCode());

        // Re‑invoke hashCode without any modification – it must stay consistent.
        assertEquals("Hash code should be stable across calls when the list is unchanged",
                     reference.hashCode(),
                     concurrentList.hashCode());

        // Mutate both lists in the same way.
        concurrentList.add(40);
        reference.add(40);

        // After mutation the hash codes must still match.
        assertEquals("Hash code should reflect changes after mutation",
                     reference.hashCode(),
                     concurrentList.hashCode());

        // Remove an element and verify again.
        concurrentList.remove(Integer.valueOf(20));
        reference.remove(Integer.valueOf(20));

        assertEquals("Hash code should reflect removal of an element",
                     reference.hashCode(),
                     concurrentList.hashCode());
    }
}

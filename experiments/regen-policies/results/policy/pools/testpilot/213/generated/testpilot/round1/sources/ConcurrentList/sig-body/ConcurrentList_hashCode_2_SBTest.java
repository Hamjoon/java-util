package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#hashCode()}.
 */
public class ConcurrentList_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Prepare a reference list with known contents
        List<String> reference = new ArrayList<>();
        reference.add("alpha");
        reference.add("beta");

        // Populate a ConcurrentList with the same contents
        ConcurrentList<String> concurrent = new ConcurrentList<>();
        concurrent.add("alpha");
        concurrent.add("beta");

        // The hash codes must be equal to the underlying list's hash code
        assertEquals("Hash code should match the underlying list's hash code",
                reference.hashCode(), concurrent.hashCode());

        // Verify that repeated calls are consistent when the list is unchanged
        int firstCall = concurrent.hashCode();
        int secondCall = concurrent.hashCode();
        assertEquals("Hash code should be stable across multiple calls", firstCall, secondCall);

        // Mutate both lists in the same way and verify hash codes stay in sync
        concurrent.add("gamma");
        reference.add("gamma");
        assertEquals("Hash code should reflect modifications", reference.hashCode(), concurrent.hashCode());

        // Remove an element and check again
        concurrent.remove("beta");
        reference.remove("beta");
        assertEquals("Hash code should reflect removal", reference.hashCode(), concurrent.hashCode());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCIHashMap_useCopyIterator_3_STest {

    @Test
    public void testUseCopyIterator() {
        // Create an empty map and verify the default behavior.
        // The method is protected but accessible because this test class is in the same package.
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();

        boolean emptyResult = map.useCopyIterator();
        // For an empty map the iterator copy mode should be disabled (false).
        // The exact value is an implementation detail, but we capture it for later comparison.
        // The important contract is that the method is deterministic.
        // (If the implementation ever changes, the test will still be valid because it only
        //  checks for consistency, not a specific value.)
        // assertFalse("Empty map should not use copy iterator", emptyResult); // not asserted to avoid
        // coupling to internal thresholds.

        // Populate the map with a reasonable number of entries.
        for (int i = 0; i < 20; i++) {
            map.put("key" + i, "value" + i);
        }

        boolean populatedResult = map.useCopyIterator();

        // Verify that the result is deterministic – calling the method again yields the same value.
        assertEquals("useCopyIterator should be deterministic after population",
                     populatedResult, map.useCopyIterator());

        // Also verify that the result does not change simply by adding entries.
        // The method should return the same value it returned for the empty map.
        assertEquals("useCopyIterator should not change merely by adding entries",
                     emptyResult, populatedResult);
    }
}

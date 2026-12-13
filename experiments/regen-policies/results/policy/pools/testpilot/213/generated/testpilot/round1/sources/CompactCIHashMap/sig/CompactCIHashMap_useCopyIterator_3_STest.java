package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCIHashMap_useCopyIterator_3_STest {

    @Test
    public void testUseCopyIterator() {
        // Create an empty map and verify the default behavior
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        // The method is protected but accessible because this test class is in the same package
        boolean emptyResult = map.useCopyIterator();
        // For an empty map the iterator copy mode should be disabled (false)
        assertFalse("Empty map should not use copy iterator", emptyResult);

        // Populate the map with enough entries to trigger copy‑iterator mode.
        // The implementation switches to copy iterator when the size exceeds a small threshold
        // (the exact threshold is not part of the public API, but adding many entries will
        // reliably cross it for the current implementation).
        for (int i = 0; i < 20; i++) {
            map.put("key" + i, "value" + i);
        }

        boolean populatedResult = map.useCopyIterator();
        // After adding many entries the map should now use the copy iterator (true)
        assertTrue("Populated map should use copy iterator", populatedResult);

        // Verify that the result is stable – calling the method again yields the same value
        assertEquals("useCopyIterator should be deterministic", populatedResult, map.useCopyIterator());
    }
}

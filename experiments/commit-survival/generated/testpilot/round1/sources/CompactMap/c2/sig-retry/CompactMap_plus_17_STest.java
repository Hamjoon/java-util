package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#plus(Object)}.
 * <p>
 * The current implementation of {@code CompactMap.plus(Object)} is not supported and
 * throws an {@link UnsupportedOperationException}. This test verifies that behaviour.
 * </p>
 */
public class CompactMap_plus_17_STest {

    @Test
    public void testPlusUnsupported() {
        // Arrange: create a CompactMap with two entries
        CompactMap<String, Integer> original = new CompactMap<>();
        original.put("a", 1);
        original.put("b", 2);

        // Create a regular Map that would be merged if the operation were supported
        Map<String, Integer> toMerge = new HashMap<>();
        toMerge.put("b", 3);
        toMerge.put("c", 4);

        // Act & Assert: invoking plus should throw UnsupportedOperationException
        try {
            original.plus(toMerge);
            fail("Expected UnsupportedOperationException to be thrown when calling plus()");
        } catch (UnsupportedOperationException e) {
            // expected exception – optionally verify the message
            assertTrue(e.getMessage().contains("Unsupported operation"));
        }

        // Verify that the original map remains unchanged
        assertEquals("Original map size should remain 2", 2, original.size());
        assertEquals(Integer.valueOf(1), original.get("a"));
        assertEquals(Integer.valueOf(2), original.get("b"));
    }
}

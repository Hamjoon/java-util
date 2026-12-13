package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the {@code minus(Object)} method of {@link CompactMap}.
 * The current implementation of {@code CompactMap} does not support the {@code minus}
 * operation and is expected to throw {@link UnsupportedOperationException}.
 */
public class CompactMap_minus_16_STest {

    @Test
    public void testMinusThrowsUnsupportedOperationException() {
        // Arrange: create a CompactMap with three entries
        CompactMap<String, Integer> original = new CompactMap<>();
        original.put("a", 1);
        original.put("b", 2);
        original.put("c", 3);

        // Act & Assert: invoking minus should throw UnsupportedOperationException
        try {
            Map<String, Integer> result = original.minus("b");
            fail("Expected UnsupportedOperationException to be thrown, but got result: " + result);
        } catch (UnsupportedOperationException e) {
            // Expected path – verify the exception message contains the expected hint
            assertTrue("Exception message should mention 'minus' operation",
                    e.getMessage().toLowerCase().contains("minus"));
        }

        // Verify that the original map remains unchanged after the failed operation
        assertTrue("Original map must still contain key 'b'", original.containsKey("b"));
        assertEquals(Integer.valueOf(2), original.get("b"));
        assertEquals("Original map should still have size 3", 3, original.size());
    }
}

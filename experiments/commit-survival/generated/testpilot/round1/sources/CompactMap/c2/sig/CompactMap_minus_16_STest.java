package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the {@code minus(Object)} method of {@link CompactMap}.
 * The method is expected to return a new map that does not contain the
 * supplied key while leaving the original map unchanged.
 */
public class CompactMap_minus_16_STest {

    @Test
    public void testMinus() {
        // Arrange: create a CompactMap with three entries
        CompactMap<String, Integer> original = new CompactMap<>();
        original.put("a", 1);
        original.put("b", 2);
        original.put("c", 3);

        // Act: remove the key "b"
        Map<String, Integer> result = original.minus("b");

        // Assert: the result is a different instance
        assertNotSame("minus should return a new map instance", original, result);

        // Assert: the result does not contain the removed key
        assertFalse("Result map must not contain the removed key", result.containsKey("b"));
        assertEquals("Result map should have size 2 after removal", 2, result.size());

        // Assert: the remaining entries are unchanged
        assertEquals(Integer.valueOf(1), result.get("a"));
        assertEquals(Integer.valueOf(3), result.get("c"));

        // Assert: the original map is untouched and still contains the removed key
        assertTrue("Original map must remain unchanged", original.containsKey("b"));
        assertEquals(Integer.valueOf(2), original.get("b"));
        assertEquals("Original map should still have size 3", 3, original.size());
    }
}

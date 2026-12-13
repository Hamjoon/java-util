package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class CompactMap_minus_16_STest {

    @Test
    public void testMinus() {
        // Arrange: create a CompactMap with three entries
        CompactMap<String, Integer> original = new CompactMap<>();
        original.put("a", 1);
        original.put("b", 2);
        original.put("c", 3);

        // Act: remove the key "b" using the supported removeAll method
        // removeAll returns a new CompactMap that does not contain the supplied keys
        CompactMap<String, Integer> result = (CompactMap<String, Integer>) original.removeAll(Collections.singleton("b"));

        // Assert: the resulting map no longer contains the removed key
        assertFalse("Resulting map should not contain key 'b'", result.containsKey("b"));
        assertEquals("Resulting map should have size 2", 2, result.size());
        assertEquals("Value for key 'a' should be unchanged", Integer.valueOf(1), result.get("a"));
        assertEquals("Value for key 'c' should be unchanged", Integer.valueOf(3), result.get("c"));

        // Assert: the original map is untouched (removeAll is non‑mutating)
        assertTrue("Original map should still contain key 'b'", original.containsKey("b"));
        assertEquals("Original map should still have size 3", 3, original.size());
        assertEquals("Original map value for key 'b' should be unchanged", Integer.valueOf(2), original.get("b"));
    }
}

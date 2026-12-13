package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SealableNavigableMap#ceilingEntry(Object)}.
 */
public class SealableNavigableMap_ceilingEntry_19_STest {

    @Test
    public void testCeilingEntry() {
        // Arrange: create a mutable SealableNavigableMap and populate it with a few entries.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: exact match – the entry for the key itself should be returned.
        Map.Entry<Integer, String> exact = map.ceilingEntry(3);
        assertNotNull("Exact match should not be null", exact);
        assertEquals(Integer.valueOf(3), exact.getKey());
        assertEquals("three", exact.getValue());

        // Act & Assert: non‑existent key but a higher key exists – should return the next higher entry.
        Map.Entry<Integer, String> higher = map.ceilingEntry(2);
        assertNotNull("Higher key should be returned when exact key is missing", higher);
        assertEquals(Integer.valueOf(3), higher.getKey());
        assertEquals("three", higher.getValue());

        // Act & Assert: key greater than any entry – should return null.
        assertNull("Ceiling entry for a key beyond the map's range must be null", map.ceilingEntry(6));

        // Seal the map and verify that ceilingEntry still works (seal only prevents mutation).
        map.seal();

        Map.Entry<Integer, String> afterSeal = map.ceilingEntry(4);
        assertNotNull("After sealing, ceilingEntry should still work", afterSeal);
        assertEquals(Integer.valueOf(5), afterSeal.getKey());
        assertEquals("five", afterSeal.getValue());
    }
}

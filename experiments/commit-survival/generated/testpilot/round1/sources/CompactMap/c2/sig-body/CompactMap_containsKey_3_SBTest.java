package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link CompactMap#containsKey(Object)} covering the different internal
 * storage strategies (empty, single entry, array‑based compact storage and delegated Map).
 */
public class CompactMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // 1. Empty map – should always return false
        CompactMap<String, String> empty = new CompactMap<>();
        assertFalse("Empty map must not contain any key", empty.containsKey("any"));

        // 2. Single entry – internal representation is a single key/value pair
        CompactMap<String, String> single = new CompactMap<>();
        single.put("one", "1");
        assertTrue("Map should contain the inserted key", single.containsKey("one"));
        assertFalse("Map should not contain a non‑existent key", single.containsKey("two"));

        // 3. Compact array representation – size between 2 and the internal compact threshold
        CompactMap<String, String> compact = new CompactMap<>();
        compact.put("alpha", "A");
        compact.put("beta", "B");
        // both keys must be found
        assertTrue(compact.containsKey("alpha"));
        assertTrue(compact.containsKey("beta"));
        // a missing key must not be found
        assertFalse(compact.containsKey("gamma"));

        // 4. Delegated Map representation – more entries than the compact threshold forces a backing Map
        CompactMap<String, Integer> large = new CompactMap<>();
        // The exact threshold is implementation‑specific; adding 12 entries reliably exceeds it
        for (int i = 0; i < 12; i++) {
            large.put("k" + i, i);
        }
        // Verify that all inserted keys are reported as present
        for (int i = 0; i < 12; i++) {
            assertTrue("Large map must contain key k" + i, large.containsKey("k" + i));
        }
        // Verify a key that was never added is reported as absent
        assertFalse("Large map must not contain an unknown key", large.containsKey("unknown"));
    }
}

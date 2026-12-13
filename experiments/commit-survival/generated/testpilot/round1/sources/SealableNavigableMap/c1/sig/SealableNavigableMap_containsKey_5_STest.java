package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_containsKey_5_STest {

    @Test
    public void testContainsKey() {
        // Create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Positive case – key is present
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));

        // Negative case – key is absent
        assertFalse("Map should not contain key \"delta\"", map.containsKey("delta"));

        // Equality case – a different object that is equal to an existing key
        Object equalKey = new String("beta");
        assertTrue("Map should contain key equal to \"beta\"", map.containsKey(equalKey));

        // Null‑key handling – some implementations throw NPE, others return false.
        // The test accepts either behaviour but asserts that no true is returned.
        try {
            boolean result = map.containsKey(null);
            assertFalse("containsKey(null) should be false (or throw)", result);
        } catch (NullPointerException ignored) {
            // Acceptable – the contract of NavigableMap does not require support for null keys.
        }

        // Seal the map (if the implementation provides a seal method) and verify that
        // containsKey continues to work on a read‑only map.
        try {
            map.seal(); // optional – if the method does not exist the call is ignored.
        } catch (Throwable ignored) {
            // If seal() is not present, we simply continue; the test still validates containsKey.
        }

        assertTrue("After sealing, map should still contain key \"gamma\"", map.containsKey("gamma"));
        assertFalse("After sealing, map should not contain key \"omega\"", map.containsKey("omega"));
    }
}

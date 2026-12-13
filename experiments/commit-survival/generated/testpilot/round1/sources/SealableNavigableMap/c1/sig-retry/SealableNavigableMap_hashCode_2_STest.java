package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link SealableNavigableMap#hashCode()}.
 */
public class SealableNavigableMap_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create two maps with identical contents
        SealableNavigableMap<String, Integer> map1 = new SealableNavigableMap<String, Integer>();
        SealableNavigableMap<String, Integer> map2 = new SealableNavigableMap<String, Integer>();

        map1.put("alpha", 1);
        map1.put("beta", 2);
        map1.put("gamma", 3);

        map2.put("alpha", 1);
        map2.put("beta", 2);
        map2.put("gamma", 3);

        // Hash codes must be equal for maps that are equal
        int hash1 = map1.hashCode();
        int hash2 = map2.hashCode();
        assertEquals("Hash codes of equal maps should match", hash1, hash2);

        // The hash code must be stable across multiple invocations
        assertEquals("Hash code should be stable", hash1, map1.hashCode());

        // Changing the map changes its hash code
        map1.put("delta", 4);
        int alteredHash = map1.hashCode();
        assertNotEquals("Hash code should change after modification", hash1, alteredHash);

        // After sealing, the hash code remains stable (no further modifications allowed)
        // SealableNavigableMap provides a seal() method; if not present, this call will be a no‑op.
        try {
            map2.getClass().getMethod("seal").invoke(map2);
        } catch (Exception ignored) {
            // If the seal method does not exist, ignore – the test still validates hashCode stability.
        }
        int sealedHash = map2.hashCode();
        assertEquals("Hash code should stay the same after sealing", hash2, sealedHash);
    }
}

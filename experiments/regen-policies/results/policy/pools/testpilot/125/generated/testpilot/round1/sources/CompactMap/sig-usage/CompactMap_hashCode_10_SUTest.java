package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#hashCode()}.
 */
public class CompactMap_hashCode_10_SUTest {

    @Test
    public void testHashCode() {
        // ---- Same content, same order ----
        CompactMap<String, Integer> cm1 = new CompactMap<>();
        cm1.put("alpha", 1);
        cm1.put("beta", 2);
        cm1.put("gamma", 3);

        CompactMap<String, Integer> cm2 = new CompactMap<>();
        cm2.put("alpha", 1);
        cm2.put("beta", 2);
        cm2.put("gamma", 3);

        assertEquals("Two CompactMaps with identical entries must have identical hashCodes",
                cm1.hashCode(), cm2.hashCode());

        // ---- Same content, different insertion order ----
        CompactMap<String, Integer> cm3 = new CompactMap<>();
        cm3.put("gamma", 3);
        cm3.put("beta", 2);
        cm3.put("alpha", 1);

        assertEquals("HashCode must be independent of insertion order",
                cm1.hashCode(), cm3.hashCode());

        // ---- Compare with a standard HashMap (Map contract) ----
        Map<String, Integer> stdMap = new HashMap<>();
        stdMap.put("alpha", 1);
        stdMap.put("beta", 2);
        stdMap.put("gamma", 3);

        assertEquals("CompactMap hashCode should be consistent with the Map contract (same as HashMap)",
                stdMap.hashCode(), cm1.hashCode());

        // ---- Mutating the map changes the hashCode ----
        int originalHash = cm1.hashCode();
        cm1.put("delta", 4);
        int mutatedHash = cm1.hashCode();
        assertNotEquals("Adding a new entry must change the hashCode", originalHash, mutatedHash);

        // ---- Null key and null value handling ----
        CompactMap<String, Integer> cmNull = new CompactMap<>();
        cmNull.put(null, null);
        cmNull.put("key", null);
        cmNull.put(null, 5); // overwrites previous null key entry

        // Build an equivalent standard map for comparison
        Map<String, Integer> stdNull = new HashMap<>();
        stdNull.put(null, 5);
        stdNull.put("key", null);

        assertEquals("CompactMap must handle null keys/values according to Map contract",
                stdNull.hashCode(), cmNull.hashCode());
    }
}

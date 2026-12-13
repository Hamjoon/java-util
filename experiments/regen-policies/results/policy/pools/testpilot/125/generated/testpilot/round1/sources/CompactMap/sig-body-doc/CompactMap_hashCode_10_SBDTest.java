package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests the {@code hashCode()} implementation of {@link CompactMap}.
 */
public class CompactMap_hashCode_10_SBDTest {

    @Test
    public void testHashCode() {
        // Helper to compute the expected entry hash code exactly as Map.Entry does.
        java.util.function.BiFunction<Object, Object, Integer> entryHash = (k, v) ->
                (k == null ? 0 : k.hashCode()) ^ (v == null ? 0 : v.hashCode());

        // ---- 1. Empty map should return 0 ------------------------------------
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertEquals("Empty CompactMap must have hashCode 0", 0, emptyMap.hashCode());

        // ---- 2. Single‑entry map ------------------------------------------------
        CompactMap<String, Integer> singleMap = new CompactMap<>();
        singleMap.put("key", 123);
        int expectedSingle = entryHash.apply("key", 123);
        assertEquals("Single‑entry CompactMap hashCode mismatch", expectedSingle, singleMap.hashCode());

        // ---- 3. Multiple‑entry map (including null key/value) ------------------
        CompactMap<String, Integer> multiMap = new CompactMap<>();
        multiMap.put("a", 1);
        multiMap.put("b", 2);
        multiMap.put(null, null);          // test null handling
        multiMap.put("c", null);
        multiMap.put(null, 99);             // another null key case

        int expectedMulti = 0;
        expectedMulti += entryHash.apply("a", 1);
        expectedMulti += entryHash.apply("b", 2);
        expectedMulti += entryHash.apply(null, null);
        expectedMulti += entryHash.apply("c", null);
        expectedMulti += entryHash.apply(null, 99);

        assertEquals("Multi‑entry CompactMap hashCode mismatch", expectedMulti, multiMap.hashCode());

        // ---- 4. Consistency with another map having the same entries ------------
        CompactMap<String, Integer> anotherMap = new CompactMap<>();
        anotherMap.put("b", 2);
        anotherMap.put("a", 1);
        anotherMap.put(null, null);
        anotherMap.put(null, 99);
        anotherMap.put("c", null);

        // The order of insertion does not affect hashCode; it must match the first map.
        assertEquals("HashCodes of equal CompactMaps must be identical", multiMap.hashCode(), anotherMap.hashCode());

        // ---- 5. Verify that hashCode changes when the map is mutated -----------
        int before = multiMap.hashCode();
        multiMap.put("newKey", 555);
        int after = multiMap.hashCode();
        assertNotEquals("HashCode should change after mutation", before, after);
    }
}

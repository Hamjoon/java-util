package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class CompactMap_withConfig_26_SBDTest {

    @Test
    public void testWithConfig() {
        // -----------------------------------------------------------------
        // 1. Build an original CompactMap with a known configuration
        // -----------------------------------------------------------------
        CompactMap<String, Integer> original = CompactMap.<String, Integer>builder()
                .caseSensitive(false)               // case‑insensitive
                .insertionOrder()                   // preserve insertion order
                .singleValueKey("id")               // original single‑value key
                .compactSize(4)                     // original compact size
                .build();

        // Populate the map – note the mixed‑case keys to test case‑insensitivity
        original.put("Key1", 1);
        original.put("key2", 2);
        original.put("Apple", 3);

        // Verify the original map is case‑insensitive
        assertEquals(Integer.valueOf(1), original.get("KEY1"));
        assertEquals(Integer.valueOf(2), original.get("KEY2"));
        assertEquals(Integer.valueOf(3), original.get("apple"));

        // -----------------------------------------------------------------
        // 2. Prepare a configuration map that changes several options
        // -----------------------------------------------------------------
        Map<String, Object> config = new HashMap<>();
        config.put(CompactMap.CASE_SENSITIVE, Boolean.TRUE);   // switch to case‑sensitive
        config.put(CompactMap.ORDERING, CompactMap.SORTED);    // sorted ordering
        config.put(CompactMap.SINGLE_KEY, "newKey");           // new single‑value key
        config.put(CompactMap.COMPACT_SIZE, 8);                // new compact size

        // -----------------------------------------------------------------
        // 3. Invoke withConfig – the new map must contain the same entries
        //    but reflect the supplied configuration
        // -----------------------------------------------------------------
        CompactMap<String, Integer> transformed = original.withConfig(config);

        // Same number of entries and same key/value pairs
        assertEquals(original.size(), transformed.size());
        assertEquals(Integer.valueOf(1), transformed.get("Key1"));
        assertEquals(Integer.valueOf(2), transformed.get("key2"));
        assertEquals(Integer.valueOf(3), transformed.get("Apple"));

        // -----------------------------------------------------------------
        // 4. Verify the configuration changes took effect
        // -----------------------------------------------------------------
        // 4a. Case‑sensitivity – a differently‑cased key should now be missing
        assertNull("Map should be case‑sensitive after config", transformed.get("KEY1"));

        // 4b. Ordering – keys must be returned in sorted (natural) order
        List<String> iterationOrder = new ArrayList<>();
        for (String k : transformed.keySet()) {
            iterationOrder.add(k);
        }
        List<String> expectedOrder = Arrays.asList("Apple", "Key1", "key2");
        assertEquals("Sorted ordering not applied", expectedOrder, iterationOrder);

        // 4c. Single‑value key – the accessor should reflect the new key
        assertEquals("newKey", transformed.getSingleValueKey());

        // 4d. Compact size – the new size should be reported
        assertEquals(8, transformed.compactSize());

        // 4e. Case‑insensitivity flag should now be false
        assertFalse("Map should no longer be case‑insensitive", transformed.isCaseInsensitive());

        // -----------------------------------------------------------------
        // 5. Verify that a null configuration argument is rejected
        // -----------------------------------------------------------------
        try {
            original.withConfig(null);
            fail("withConfig(null) should have thrown an exception");
        } catch (Exception e) {
            // The implementation uses Convention.throwIfNull which throws
            // IllegalArgumentException or NullPointerException – accept either.
            assertTrue(e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }
}

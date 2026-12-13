package com.cedarsoftware.util;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_copy_1_SBTest {

    /**
     * Subclass that makes the protected {@code copy} method visible for testing.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {
        @Override
        public Map<K, V> copy(Map<K, V> source, Map<K, V> dest) {
            // delegate to the original protected implementation
            return super.copy(source, dest);
        }
    }

    @Test
    public void testCopy() {
        // ----- prepare source -------------------------------------------------
        Map<Object, Object> source = new HashMap<>();

        // a plain String – the map should treat it case‑insensitively
        source.put("MixedCaseKey", "value1");

        // a non‑String key – must be copied unchanged (identity preserved)
        Integer intKey = 42;
        source.put(intKey, "value3");

        // another non‑String key (custom object) – also identity‑preserved
        Object customKey = new Object();
        source.put(customKey, "value4");

        // ----- destination ----------------------------------------------------
        CaseInsensitiveMap<Object, Object> dest = new CaseInsensitiveMap<>();

        // ----- invoke protected copy via subclass -----------------------------
        TestableCaseInsensitiveMap<Object, Object> testable = new TestableCaseInsensitiveMap<>();
        testable.copy(source, dest);

        // ----- assertions -----------------------------------------------------

        // size must match
        assertEquals("Destination map should contain the same number of entries as source",
                source.size(), dest.size());

        // 1. String key must be retrievable case‑insensitively
        assertEquals("Case‑insensitive lookup must succeed",
                "value1", dest.get("mixedcasekey"));
        assertEquals("Original case lookup must also succeed",
                "value1", dest.get("MixedCaseKey"));

        // Verify that the stored key is *not* a plain String (the map wraps it)
        boolean foundWrappedStringKey = false;
        for (Object k : dest.keySet()) {
            if (k instanceof String) {
                // if the map kept the raw String, the test would fail
                if ("MixedCaseKey".equals(k)) {
                    fail("String key should have been wrapped to a case‑insensitive representation");
                }
            } else {
                // any non‑String key that equalsIgnoreCase to the original is acceptable
                // (the actual wrapper class is internal, we just ensure it's not a raw String)
                if (k != null && k.toString().equalsIgnoreCase("MixedCaseKey")) {
                    foundWrappedStringKey = true;
                }
            }
        }
        assertTrue("Wrapped key for the String entry should be present", foundWrappedStringKey);

        // 2. Non‑String keys must be the *same* instances as in the source map
        assertTrue("Integer key must be present", dest.containsKey(intKey));
        assertSame("Integer key instance must be identical after copy",
                intKey, dest.keySet().stream().filter(k -> k == intKey).findFirst().orElse(null));
        assertEquals("Value for the Integer key must be preserved", "value3", dest.get(intKey));

        assertTrue("Custom object key must be present", dest.containsKey(customKey));
        assertSame("Custom object key instance must be identical after copy",
                customKey, dest.keySet().stream().filter(k -> k == customKey).findFirst().orElse(null));
        assertEquals("Value for the custom object key must be preserved", "value4", dest.get(customKey));
    }
}

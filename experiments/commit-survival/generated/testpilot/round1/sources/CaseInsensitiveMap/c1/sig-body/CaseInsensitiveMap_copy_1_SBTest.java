package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveString;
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
        // Prepare a source map with a mixture of key types
        Map<Object, Object> source = new HashMap<>();
        source.put("MixedCaseKey", "value1");                     // plain String – should become CaseInsensitiveString
        source.put(new CaseInsensitiveString("AlreadyCIS"), "value2"); // already a CaseInsensitiveString – should stay as‑is
        source.put(42, "value3");                               // non‑String key – should stay unchanged

        // Destination map – we use a fresh CaseInsensitiveMap to also verify its case‑insensitive behaviour
        CaseInsensitiveMap<Object, Object> dest = new CaseInsensitiveMap<>();

        // Use the testable subclass to invoke the protected copy method
        TestableCaseInsensitiveMap<Object, Object> map = new TestableCaseInsensitiveMap<>();
        map.copy(source, dest);

        // ---- Assertions ---------------------------------------------------------

        // Size must match source size
        assertEquals("Destination map should contain the same number of entries as source", source.size(), dest.size());

        // 1. String key must have been wrapped into a CaseInsensitiveString
        Object wrappedKey = null;
        for (Object k : dest.keySet()) {
            if (k instanceof CaseInsensitiveString && ((CaseInsensitiveString) k).equalsIgnoreCase("MixedCaseKey")) {
                wrappedKey = k;
                break;
            }
        }
        assertNotNull("String key should be wrapped into a CaseInsensitiveString", wrappedKey);
        assertEquals("Value for the wrapped key must be preserved", "value1", dest.get(wrappedKey));

        // The map should also be able to retrieve the value using a different case
        assertEquals("Case‑insensitive lookup must succeed", "value1", dest.get("mixedcasekey"));

        // 2. Existing CaseInsensitiveString key must be unchanged (same instance)
        CaseInsensitiveString originalCIS = new CaseInsensitiveString("AlreadyCIS");
        assertTrue("Destination must contain the original CaseInsensitiveString key",
                dest.containsKey(originalCIS));
        assertSame("The key instance should be the same as the original (no new wrapper)", originalCIS, 
                dest.keySet().stream()
                        .filter(k -> k instanceof CaseInsensitiveString && ((CaseInsensitiveString) k).equalsIgnoreCase("AlreadyCIS"))
                        .findFirst()
                        .orElse(null));
        assertEquals("Value for the original CaseInsensitiveString key must be preserved", "value2", dest.get(originalCIS));

        // 3. Non‑String key must be copied unchanged
        assertTrue("Non‑String key (Integer) must be present", dest.containsKey(42));
        assertEquals("Value for the Integer key must be preserved", "value3", dest.get(42));
    }
}

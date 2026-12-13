package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected copy(Map<K,V>,Map<K,V>) method of {@link CaseInsensitiveMap}.
 */
public class CaseInsensitiveMap_copy_5_SBTest {

    /**
     * Subclass that makes the protected copy method visible for testing.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {
        public Map<K, V> copyPublic(Map<K, V> source, Map<K, V> dest) {
            // invoke the protected method from the superclass
            return super.copy(source, dest);
        }
    }

    @Test
    public void testCopy() {
        TestableCaseInsensitiveMap<String, Integer> helper = new TestableCaseInsensitiveMap<>();

        // ------------------------------------------------------------
        // 1. Copy from a regular HashMap (String keys) into a plain HashMap.
        //    The copy method should copy the entries unchanged – the keys
        //    remain plain Strings and therefore look‑ups are case‑sensitive.
        // ------------------------------------------------------------
        Map<String, Integer> sourcePlain = new HashMap<>();
        sourcePlain.put("One", 1);
        sourcePlain.put("Two", 2);

        Map<String, Integer> destPlain = new HashMap<>();
        helper.copyPublic(sourcePlain, destPlain);

        // The destination map should contain the same number of entries.
        assertEquals("Destination map should have 2 entries", 2, destPlain.size());

        // Look‑ups must be case‑sensitive because the keys are plain Strings.
        assertEquals(Integer.valueOf(1), destPlain.get("One"));
        assertEquals(Integer.valueOf(2), destPlain.get("Two"));
        assertNull("Case‑different lookup should fail for plain String keys", destPlain.get("ONE"));
        assertNull("Case‑different lookup should fail for plain String keys", destPlain.get("one"));
        assertNull("Case‑different lookup should fail for plain String keys", destPlain.get("TWO"));
        assertNull("Case‑different lookup should fail for plain String keys", destPlain.get("two"));

        // Verify that all keys are indeed instances of String.
        for (Object key : destPlain.keySet()) {
            assertTrue("All keys should be plain Strings", key instanceof String);
        }

        // ------------------------------------------------------------
        // 2. Copy from a CaseInsensitiveMap (which stores CIString keys) into a plain HashMap.
        //    The copy method should preserve the internal CIString keys, so the resulting
        //    map continues to behave case‑insensitively.
        // ------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> sourceCI = new CaseInsensitiveMap<>();
        sourceCI.put("Alpha", 10);
        sourceCI.put("Beta", 20);

        Map<String, Integer> destFromCI = new HashMap<>();
        helper.copyPublic(sourceCI, destFromCI);

        // The destination map should contain the same number of entries.
        assertEquals("Destination map should have 2 entries", 2, destFromCI.size());

        // Because the keys are CIString, look‑ups are case‑insensitive.
        assertEquals(Integer.valueOf(10), destFromCI.get("Alpha"));
        assertEquals(Integer.valueOf(10), destFromCI.get("alpha"));
        assertEquals(Integer.valueOf(20), destFromCI.get("Beta"));
        assertEquals(Integer.valueOf(20), destFromCI.get("beta"));

        // Verify that at least one key is not a plain String (i.e., it is a CIString).
        boolean foundNonStringKey = false;
        for (Object key : destFromCI.keySet()) {
            if (!(key instanceof String)) {
                foundNonStringKey = true;
                break;
            }
        }
        assertTrue("At least one key should be the internal CIString wrapper", foundNonStringKey);
    }
}

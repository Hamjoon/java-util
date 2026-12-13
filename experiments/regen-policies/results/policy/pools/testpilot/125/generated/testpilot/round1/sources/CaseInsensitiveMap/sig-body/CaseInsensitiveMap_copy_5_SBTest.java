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
        //    The copy method should wrap the String keys with the internal
        //    case‑insensitive key type (CIString).  The resulting map must
        //    behave case‑insensitively.
        // ------------------------------------------------------------
        Map<String, Integer> sourcePlain = new HashMap<>();
        sourcePlain.put("One", 1);
        sourcePlain.put("Two", 2);

        Map<String, Integer> destPlain = new HashMap<>();
        helper.copyPublic(sourcePlain, destPlain);

        // The destination map should contain the same number of entries.
        assertEquals("Destination map should have 2 entries", 2, destPlain.size());

        // Because the keys are wrapped in CIString, look‑ups must be case‑insensitive.
        assertEquals(Integer.valueOf(1), destPlain.get("ONE"));
        assertEquals(Integer.valueOf(1), destPlain.get("one"));
        assertEquals(Integer.valueOf(2), destPlain.get("TWO"));
        assertEquals(Integer.valueOf(2), destPlain.get("two"));

        // The actual key objects stored are not plain Strings.
        // Verify that at least one key is not an instance of String.
        boolean foundNonStringKey = false;
        for (Object key : destPlain.keySet()) {
            if (!(key instanceof String)) {
                foundNonStringKey = true;
                break;
            }
        }
        assertTrue("At least one key should be the internal CIString wrapper", foundNonStringKey);

        // ------------------------------------------------------------
        // 2. Copy from a CaseInsensitiveMap (which produces CaseInsensitiveEntry)
        //    into a plain HashMap.  The copy method should preserve the original
        //    String keys (i.e., not wrap them again).
        // ------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> sourceCI = new CaseInsensitiveMap<>();
        sourceCI.put("Alpha", 10);
        sourceCI.put("Beta", 20);

        Map<String, Integer> destFromCI = new HashMap<>();
        helper.copyPublic(sourceCI, destFromCI);

        // The destination map should contain the original String keys.
        assertEquals(Integer.valueOf(10), destFromCI.get("Alpha"));
        assertEquals(Integer.valueOf(20), destFromCI.get("Beta"));

        // Because the keys are plain Strings, look‑ups are case‑sensitive.
        assertNull("Lookup with different case should fail for plain String keys", destFromCI.get("alpha"));
        assertNull("Lookup with different case should fail for plain String keys", destFromCI.get("beta"));
    }
}

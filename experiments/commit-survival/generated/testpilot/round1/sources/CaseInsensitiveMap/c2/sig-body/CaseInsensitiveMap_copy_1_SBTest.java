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
    private static class TestableCaseInsensitiveMap extends CaseInsensitiveMap<Object, Object> {
        @SuppressWarnings("unchecked")
        public Map<Object, Object> copyPublic(Map<Object, Object> source, Map<Object, Object> dest) {
            return super.copy(source, dest);
        }
    }

    @Test
    public void testCopy() {
        // ----- arrange -------------------------------------------------------
        // source map contains a plain String key and a pre‑wrapped CaseInsensitiveString key
        Map<Object, Object> source = new HashMap<>();
        source.put("alpha", "valueAlpha");

        CaseInsensitiveString cisKey = new CaseInsensitiveString("beta");
        source.put(cisKey, "valueBeta");

        Map<Object, Object> dest = new HashMap<>();

        TestableCaseInsensitiveMap map = new TestableCaseInsensitiveMap();

        // ----- act -----------------------------------------------------------
        Map<Object, Object> returned = map.copyPublic(source, dest);

        // ----- assert ---------------------------------------------------------
        // The method should return the destination map instance
        assertSame("copy should return the destination map", dest, returned);

        // Destination should contain exactly two entries
        assertEquals("Destination map size", 2, dest.size());

        // 1. Plain String key must be wrapped into a CaseInsensitiveString
        Object wrappedKey = null;
        for (Object k : dest.keySet()) {
            if (k instanceof CaseInsensitiveString && ((CaseInsensitiveString) k).equalsIgnoreCase("alpha")) {
                wrappedKey = k;
                break;
            }
        }
        assertNotNull("String key should be wrapped as CaseInsensitiveString", wrappedKey);
        assertTrue("Wrapped key must be a CaseInsensitiveString", wrappedKey instanceof CaseInsensitiveString);
        assertEquals("Value for wrapped key", "valueAlpha", dest.get(wrappedKey));

        // 2. Existing CaseInsensitiveString key must be preserved (same instance)
        assertTrue("Destination must contain the original CaseInsensitiveString key", dest.containsKey(cisKey));
        assertEquals("Value for original CaseInsensitiveString key", "valueBeta", dest.get(cisKey));
        // Verify that the key object stored is the exact same instance
        Object storedKey = null;
        for (Map.Entry<Object, Object> e : dest.entrySet()) {
            if (e.getValue().equals("valueBeta")) {
                storedKey = e.getKey();
                break;
            }
        }
        assertSame("The key object for 'beta' should be the original instance", cisKey, storedKey);
    }
}

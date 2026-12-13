package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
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
    public void testCopy() throws Exception {
        // ----- arrange -------------------------------------------------------
        // source map contains a plain String key and a pre‑wrapped CaseInsensitiveString key
        Map<Object, Object> source = new HashMap<>();
        source.put("alpha", "valueAlpha");

        // Load the (possibly non‑public) CaseInsensitiveString class via reflection
        Class<?> cisClass = Class.forName("com.cedarsoftware.util.CaseInsensitiveString");
        Constructor<?> cisCtor = cisClass.getConstructor(String.class);
        Object cisKey = cisCtor.newInstance("beta");               // new CaseInsensitiveString("beta")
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
            // we consider a key wrapped if its class is the CIS class (or a subclass)
            if (cisClass.isInstance(k)) {
                // invoke equalsIgnoreCase via reflection
                Method eqIgnoreCase = cisClass.getMethod("equalsIgnoreCase", String.class);
                Boolean matches = (Boolean) eqIgnoreCase.invoke(k, "alpha");
                if (Boolean.TRUE.equals(matches)) {
                    wrappedKey = k;
                    break;
                }
            }
        }
        assertNotNull("String key should be wrapped as CaseInsensitiveString", wrappedKey);
        assertTrue("Wrapped key must be a CaseInsensitiveString", cisClass.isInstance(wrappedKey));
        assertEquals("Value for wrapped key", "valueAlpha", dest.get(wrappedKey));

        // 2. Existing CaseInsensitiveString key must be preserved (same instance)
        assertTrue("Destination must contain the original CaseInsensitiveString key", dest.containsKey(cisKey));
        assertEquals("Value for original CaseInsensitiveString key", "valueBeta", dest.get(cisKey));

        // Verify that the key object stored is the exact same instance
        Object storedKey = null;
        for (Map.Entry<Object, Object> e : dest.entrySet()) {
            if ("valueBeta".equals(e.getValue())) {
                storedKey = e.getKey();
                break;
            }
        }
        assertSame("The key object for 'beta' should be the original instance", cisKey, storedKey);
    }
}

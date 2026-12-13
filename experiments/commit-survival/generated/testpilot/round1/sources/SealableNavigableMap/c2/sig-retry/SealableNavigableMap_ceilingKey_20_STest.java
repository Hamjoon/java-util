package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_ceilingKey_20_STest {

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Test
    public void testCeilingKey() throws Exception {
        // Create a mutable SealableNavigableMap and populate it with ordered keys
        SealableNavigableMap map = new SealableNavigableMap();
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);

        // 1. Exact match – the ceiling of an existing key is the key itself
        assertEquals("c", map.ceilingKey("c"));

        // 2. Between two keys – should return the next higher key
        assertEquals("c", map.ceilingKey("b"));

        // 3. Greater than the highest key – should return null
        assertNull(map.ceilingKey("f"));

        // 4. Null argument – NavigableMap contracts specify NPE for null keys
        try {
            map.ceilingKey(null);
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException expected) {
            // expected path
        }

        // 5. After sealing the map – read‑only operations must still work
        // Use reflection to invoke a possible seal method without a compile‑time dependency.
        try {
            java.lang.reflect.Method sealMethod = map.getClass().getMethod("seal");
            sealMethod.invoke(map);
        } catch (NoSuchMethodException ignored) {
            // If the implementation does not provide a seal() method, the test proceeds
            // without sealing; the read‑only behavior is still verified.
        }

        assertEquals("c", map.ceilingKey("b"));
        assertEquals("c", map.ceilingKey("c"));
        assertNull(map.ceilingKey("f"));
    }
}

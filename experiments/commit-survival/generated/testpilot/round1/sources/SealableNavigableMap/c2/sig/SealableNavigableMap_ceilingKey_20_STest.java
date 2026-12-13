package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_ceilingKey_20_STest {

    @Test
    public void testCeilingKey() {
        // Create a mutable SealableNavigableMap and populate it with ordered keys
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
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
        map.seal();
        assertEquals("c", map.ceilingKey("b"));
        assertEquals("c", map.ceilingKey("c"));
        assertNull(map.ceilingKey("f"));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_equals_1_STest {

    @Test
    public void testEquals() {
        // Create two maps with identical contents
        SealableNavigableMap<String, Integer> map1 = new SealableNavigableMap<>();
        map1.put("alpha", 1);
        map1.put("beta", 2);
        map1.put("gamma", 3);

        SealableNavigableMap<String, Integer> map2 = new SealableNavigableMap<>();
        map2.put("alpha", 1);
        map2.put("beta", 2);
        map2.put("gamma", 3);

        // Reflexive
        assertTrue(map1.equals(map1));

        // Symmetric and same contents
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));

        // Seal one of the maps and verify equality still holds
        try {
            // If the class provides a seal method, invoke it; otherwise ignore
            map2.getClass().getMethod("seal").invoke(map2);
        } catch (Exception ignored) {
            // No seal method – the test still validates equals without sealing
        }
        assertTrue(map1.equals(map2));

        // Different map (different value)
        SealableNavigableMap<String, Integer> map3 = new SealableNavigableMap<>();
        map3.put("alpha", 1);
        map3.put("beta", 2);
        map3.put("gamma", 99); // different value
        assertFalse(map1.equals(map3));

        // Different map (different key set)
        SealableNavigableMap<String, Integer> map4 = new SealableNavigableMap<>();
        map4.put("alpha", 1);
        map4.put("beta", 2);
        // missing "gamma"
        assertFalse(map1.equals(map4));

        // Comparison with null
        assertFalse(map1.equals(null));

        // Comparison with an unrelated type
        assertFalse(map1.equals("not a map"));
    }
}

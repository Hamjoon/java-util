package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsKey_4_STest {

    @Test
    public void testContainsKey() {
        // Create a CompactMap and populate it with keys of different types
        CompactMap<Object, String> map = new CompactMap<>();
        String keyString = "keyString";
        Integer keyInt = 42;
        map.put(keyString, "value1");
        map.put(keyInt, "value2");

        // Positive cases: the map should report true for keys that are present
        assertTrue("Map should contain the original String key", map.containsKey(keyString));
        assertTrue("Map should contain the original Integer key", map.containsKey(keyInt));

        // Equality check: a different String instance that is equal should also be found
        assertTrue("Map should contain an equal String key (different instance)", map.containsKey(new String("keyString")));

        // Negative cases: keys that were never added should return false
        assertFalse("Map should not contain a non‑existent String key", map.containsKey("unknown"));
        assertFalse("Map should not contain a key of an unrelated type", map.containsKey(99L));

        // After removal, the key should no longer be reported as present
        map.remove(keyString);
        assertFalse("Map should not contain the String key after removal", map.containsKey(keyString));
    }
}

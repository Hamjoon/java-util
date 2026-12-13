package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_18_SUTest {

    @Test
    public void testReplace() {
        // Concrete implementation of the abstract null‑safe map.
        ConcurrentMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // 1. Replacing a non‑existent key should return null and leave the map unchanged.
        assertNull("replace on missing key must return null", map.replace("missing", 10));
        assertFalse("map must not contain the key after failed replace", map.containsKey("missing"));

        // 2. Replacing an existing key with a non‑null value should return the old value
        //    and store the new value.
        map.put("present", 20);
        Integer oldValue = map.replace("present", 30);
        assertEquals("replace should return the previous value", Integer.valueOf(20), oldValue);
        assertEquals("new value must be stored", Integer.valueOf(30), map.get("present"));

        // 3. Replacing a key whose current value is null should return null (the old value)
        //    and store the new non‑null value.
        map.put("nullValue", null);
        Integer oldNull = map.replace("nullValue", 40);
        assertNull("replace should return null when the previous value was null", oldNull);
        assertEquals("new value must replace the null", Integer.valueOf(40), map.get("nullValue"));
    }
}

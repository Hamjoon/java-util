package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class TrackingMap_remove_5_SBUTest {

    @Test
    public void testRemove() throws Exception {
        // create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // read a key so that it is recorded in the internal read‑keys set
        assertEquals(Integer.valueOf(10), map.get("alpha"));

        // obtain the private fields via reflection
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Integer> internalMap = (Map<String, Integer>) internalMapField.get(map);

        // pre‑conditions
        assertTrue("readKeys should contain the accessed key", readKeys.contains("alpha"));
        assertTrue("internalMap should contain the key before removal", internalMap.containsKey("alpha"));

        // remove the key and verify the returned value
        Integer removed = map.remove("alpha");
        assertEquals("remove should return the previous value", Integer.valueOf(10), removed);

        // post‑conditions
        assertFalse("readKeys should no longer contain the removed key", readKeys.contains("alpha"));
        assertFalse("internalMap should no longer contain the removed key", internalMap.containsKey("alpha"));

        // removing a non‑existent key should return null and not affect the sets
        Integer missing = map.remove("delta");
        assertNull("remove of absent key should return null", missing);
        assertFalse("readKeys should still not contain the absent key", readKeys.contains("delta"));
        assertFalse("internalMap should still not contain the absent key", internalMap.containsKey("delta"));
    }
}

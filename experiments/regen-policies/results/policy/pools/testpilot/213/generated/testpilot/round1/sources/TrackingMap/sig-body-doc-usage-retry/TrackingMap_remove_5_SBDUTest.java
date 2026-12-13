package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.lang.reflect.Field;

public class TrackingMap_remove_5_SBDUTest {

    @Test
    public void testRemove() throws Exception {
        // create a TrackingMap backed by a regular HashMap
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);

        // populate the map
        map.put("a", 1);
        map.put("b", 2);

        // access a key so that it is recorded in the read‑keys set
        assertEquals(Integer.valueOf(1), map.get("a"));

        // obtain the private readKeys field via reflection
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // verify that the accessed key is present in the read‑keys set
        assertTrue("readKeys should contain 'a' after get()", readKeys.contains("a"));
        assertFalse("readKeys should not contain 'b' before it is accessed", readKeys.contains("b"));

        // remove the accessed key
        Integer removedValue = map.remove("a");
        assertEquals("remove should return the previous value", Integer.valueOf(1), removedValue);
        assertFalse("map should no longer contain key 'a' after removal", map.containsKey("a"));

        // The read‑keys set records keys that have been read, not keys that are currently present.
        // Therefore the key 'a' should still be present in the read‑keys set after removal.
        assertTrue("readKeys should still contain 'a' after removal", readKeys.contains("a"));

        // remove a key that does not exist
        Integer missingRemoval = map.remove("c");
        assertNull("remove of non‑existent key should return null", missingRemoval);

        // The read‑keys set should remain unchanged – it still only contains keys that were accessed.
        assertEquals("readKeys should still contain exactly the keys that were accessed", 
                     Set.of("a"), readKeys);
    }
}

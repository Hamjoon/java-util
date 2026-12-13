package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class TrackingMap_isEmpty_7_SUTest {

    @Test
    public void testIsEmpty() {
        // 1. A newly created TrackingMap must be empty.
        // TrackingMap does not have a no‑arg constructor, so we initialise it with an empty backing map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        assertTrue("New map should be empty", map.isEmpty());

        // 2. After adding a single entry it must report non‑empty.
        map.put("one", 1);
        assertFalse("Map with one entry should not be empty", map.isEmpty());

        // 3. Removing that entry returns the map to the empty state.
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // 4. Adding multiple entries via putAll also makes it non‑empty.
        Map<String, Integer> bulk = new HashMap<>();
        bulk.put("a", 10);
        bulk.put("b", 20);
        map.putAll(bulk);
        assertFalse("Map should not be empty after putAll", map.isEmpty());

        // 5. clear() must bring the map back to empty.
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());

        // 6. Adding then replacing the same key does not affect emptiness.
        map.put("key", 5);
        assertFalse("Map should be non‑empty after first put", map.isEmpty());
        map.put("key", 6); // replace existing value
        assertFalse("Map should remain non‑empty after replacing a value", map.isEmpty());

        // 7. Using Collections.emptyMap() via putAll should not change emptiness when the source is empty.
        map.clear();
        map.putAll(Collections.emptyMap());
        assertTrue("Map should stay empty after putAll with an empty map", map.isEmpty());
    }
}

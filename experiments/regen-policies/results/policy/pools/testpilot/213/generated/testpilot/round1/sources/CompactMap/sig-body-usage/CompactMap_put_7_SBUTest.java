package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_put_7_SBUTest {

    @Test
    public void testPut() {
        // ---- Simple first insertion and overwrite ----
        CompactMap<String, Object> map = new CompactMap<>();
        // first insertion returns null
        Object previous = map.put("key1", "value1");
        assertNull("First insertion should return null", previous);
        assertEquals("value1", map.get("key1"));
        assertEquals(1, map.size());

        // overwriting the same key returns the old value
        previous = map.put("key1", "value2");
        assertEquals("value1", previous);
        assertEquals("value2", map.get("key1"));
        assertEquals(1, map.size());

        // inserting a second distinct key
        previous = map.put("key2", "value2");
        assertNull("Insertion of a new key should return null", previous);
        assertEquals("value2", map.get("key2"));
        assertEquals(2, map.size());

        // ---- Path where internal storage is a compact Object[] ----
        CompactMap<String, Object> arrayMap = new CompactMap<>();
        Object[] compactArray = new Object[]{"a", "b"};
        // store an Object[] as the first value – this puts the map into the compact array state
        previous = arrayMap.put("arrayKey", compactArray);
        assertNull(previous);
        // next put should trigger putInCompactArray()
        previous = arrayMap.put("anotherKey", "anotherValue");
        assertNull(previous);
        assertEquals(compactArray, arrayMap.get("arrayKey"));
        assertEquals("anotherValue", arrayMap.get("anotherKey"));
        assertEquals(2, arrayMap.size());

        // ---- Transition to backing Map after exceeding compact size ----
        CompactMap<Integer, String> largeMap = new CompactMap<>();
        for (int i = 0; i < 10; i++) {
            largeMap.put(i, "val" + i);
        }
        assertEquals("Map should contain 10 entries after bulk insertion", 10, largeMap.size());
        for (int i = 0; i < 10; i++) {
            assertEquals("val" + i, largeMap.get(i));
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_ceilingKey_15_SBUTest {

    @Test
    public void testCeilingKey() {
        // Create a null‑safe concurrent navigable map and populate it
        ConcurrentNavigableMapNullSafe<String, String> map = new ConcurrentNavigableMapNullSafe<>();

        // The map should treat null as the smallest possible key
        map.put(null, "nullValue");
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");

        // 1. Ceiling of null is null (the key itself)
        assertNull("Ceiling of null should be null (the key itself)", map.ceilingKey(null));

        // 2. Exact match returns the same key
        assertEquals("Ceiling of existing key 'a' should be 'a'", "a", map.ceilingKey("a"));

        // 3. Non‑existent key between existing keys returns the next higher key
        assertEquals("Ceiling of 'aa' should be 'b'", "b", map.ceilingKey("aa"));
        assertEquals("Ceiling of 'b' should be 'b'", "b", map.ceilingKey("b"));
        assertEquals("Ceiling of 'bb' should be 'c'", "c", map.ceilingKey("bb"));

        // 4. Key greater than any existing key returns null
        assertNull("Ceiling of 'd' (greater than any key) should be null", map.ceilingKey("d"));

        // 5. Empty map returns null for any key
        ConcurrentNavigableMapNullSafe<String, String> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        assertNull("Ceiling on an empty map should be null", emptyMap.ceilingKey("any"));
        assertNull("Ceiling of null on an empty map should be null", emptyMap.ceilingKey(null));
    }
}

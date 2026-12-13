package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsKey_3_SBDUTest {

    @Test
    public void testContainsKey() {
        // 1. Empty CompactMap should report false for any key
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertFalse("Empty map should not contain any key", emptyMap.containsKey("any"));
        assertFalse("Empty map should not contain null key", emptyMap.containsKey(null));

        // 2. Single‑entry map (the internal representation is a single key/value pair)
        CompactMap<String, Integer> singleMap = new CompactMap<>();
        singleMap.put("one", 1);
        assertTrue("Map should contain the inserted key 'one'", singleMap.containsKey("one"));
        assertFalse("Map should not contain a non‑existent key 'two'", singleMap.containsKey("two"));
        assertFalse("Map should not contain null when null was not inserted", singleMap.containsKey(null));

        // 3. Multi‑entry map that stays in the compact array representation
        // (CompactMap switches to a regular Map only after a certain size; we stay below that threshold)
        CompactMap<String, Integer> arrayMap = new CompactMap<>();
        arrayMap.put("a", 10);
        arrayMap.put("b", 20);
        arrayMap.put("c", 30);
        assertTrue("Array‑backed map should contain key 'b'", arrayMap.containsKey("b"));
        assertFalse("Array‑backed map should not contain key 'z'", arrayMap.containsKey("z"));

        // 4. Multi‑entry map that forces the internal Map representation (size > compactSize)
        // We add enough entries to exceed the typical compact size (which is 8 in the library).
        CompactMap<String, Integer> largeMap = new CompactMap<>();
        for (int i = 0; i < 12; i++) {
            largeMap.put("k" + i, i);
        }
        assertTrue("Large map should contain key 'k5'", largeMap.containsKey("k5"));
        assertFalse("Large map should not contain key 'missing'", largeMap.containsKey("missing"));

        // 5. Null key handling – CompactMap permits null keys just like java.util.HashMap
        CompactMap<String, Integer> nullKeyMap = new CompactMap<>();
        nullKeyMap.put(null, 999);
        assertTrue("Map should contain the null key after insertion", nullKeyMap.containsKey(null));
        assertFalse("Map should not contain a non‑existent key", nullKeyMap.containsKey("notNull"));
    }
}

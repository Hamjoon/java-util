package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#putAll(Map)}.
 */
public class CompactMap_putAll_9_SBDTest {

    @Test
    public void testPutAll() {
        // 1. putAll(null) must throw NullPointerException
        CompactMap<String, Integer> map = new CompactMap<>();
        try {
            map.putAll(null);
            fail("Expected NullPointerException when passing null to putAll");
        } catch (NullPointerException ignored) {
            // expected
        }

        // 2. putAll(emptyMap) must leave the map unchanged
        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("a", 1);
        map2.putAll(Collections.emptyMap());
        assertEquals("Size should remain 1 after putting an empty map", 1, map2.size());
        assertEquals("Existing entry must stay intact", Integer.valueOf(1), map2.get("a"));

        // 3. Normal putAll copies all entries
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 2);
        source.put("c", 3);
        map2.putAll(source);
        assertEquals("Size should be 3 after adding two new entries", 3, map2.size());
        assertEquals(Integer.valueOf(2), map2.get("b"));
        assertEquals(Integer.valueOf(3), map2.get("c"));
        assertEquals(Integer.valueOf(1), map2.get("a"));

        // 4. Transition from compact to map storage when size exceeds the compact threshold
        //    (Assumes CompactMap has a constructor CompactMap(int compactSize))
        CompactMap<String, Integer> map3 = new CompactMap<String, Integer>(2); // compactSize = 2
        Map<String, Integer> firstBatch = new HashMap<>();
        firstBatch.put("x", 10);
        firstBatch.put("y", 20);
        map3.putAll(firstBatch);               // fills up to compactSize
        assertEquals("Map should contain 2 entries after first putAll", 2, map3.size());

        Map<String, Integer> secondBatch = new HashMap<>();
        secondBatch.put("z", 30);               // pushes size beyond compactSize
        map3.putAll(secondBatch);
        assertEquals("Map should contain 3 entries after exceeding compactSize", 3, map3.size());
        assertEquals(Integer.valueOf(10), map3.get("x"));
        assertEquals(Integer.valueOf(20), map3.get("y"));
        assertEquals(Integer.valueOf(30), map3.get("z"));
    }
}

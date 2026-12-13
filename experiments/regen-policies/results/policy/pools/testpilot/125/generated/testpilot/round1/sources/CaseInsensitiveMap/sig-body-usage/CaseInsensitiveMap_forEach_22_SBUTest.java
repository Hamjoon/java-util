package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_forEach_22_SBUTest {

    @Test
    public void testForEach() {
        // Create a case‑insensitive map and add entries, including a duplicate key with different case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);          // first insertion of the key (original case preserved)
        map.put("ONE", 10);         // same logical key, different case – should replace the value but keep original key
        map.put("two", 2);
        map.put("THREE", 3);

        // Collect the keys and values supplied to the BiConsumer by forEach
        List<String> keysSeen = new ArrayList<>();
        List<Integer> valuesSeen = new ArrayList<>();
        BiConsumer<? super String, ? super Integer> collector = (k, v) -> {
            keysSeen.add(k);
            valuesSeen.add(v);
        };

        map.forEach(collector);

        // The map should contain exactly three logical entries (duplicate key merged)
        assertEquals("Unexpected number of entries visited", 3, keysSeen.size());

        // Verify that the original key objects (preserving case) are the ones passed to the action
        assertTrue("Key 'One' (original case) not seen", keysSeen.contains("One"));
        assertTrue("Key 'two' not seen", keysSeen.contains("two"));
        assertTrue("Key 'THREE' not seen", keysSeen.contains("THREE"));

        // Verify that the values correspond to the latest put for the duplicate key
        assertTrue("Value 10 (updated) not seen", valuesSeen.contains(10));
        assertTrue("Value 2 not seen", valuesSeen.contains(2));
        assertTrue("Value 3 not seen", valuesSeen.contains(3));

        // Ensure that the duplicate key did not create a second entry with a different case
        long distinctKeyCount = keysSeen.stream().distinct().count();
        assertEquals("Duplicate case‑insensitive key produced extra entry", 3, distinctKeyCount);
    }
}

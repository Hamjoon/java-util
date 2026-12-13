package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

public class CompactMap_builder_29_SBDUTest {

    @Test
    public void testBuilder() {
        // Test case‑insensitive behavior
        CompactMap<String, String> ciMap = CompactMap.<String, String>builder()
                .caseSensitive(false)
                .build();

        ciMap.put("Key", "first");
        ciMap.put("key", "second"); // should replace the previous entry

        assertEquals("Map should contain only one entry when caseSensitive is false", 1, ciMap.size());
        // Retrieval should be case‑insensitive as well
        assertEquals("second", ciMap.get("KEY"));
        assertEquals("second", ciMap.get("kEy"));

        // Test sorted order behavior
        CompactMap<String, Integer> sortedMap = CompactMap.<String, Integer>builder()
                .sortedOrder()
                .build();

        sortedMap.put("b", 2);
        sortedMap.put("a", 1);
        sortedMap.put("c", 3);

        Iterator<String> it = sortedMap.keySet().iterator();
        assertTrue("Sorted map should have three entries", it.hasNext());
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse("No more entries should remain", it.hasNext());
    }
}

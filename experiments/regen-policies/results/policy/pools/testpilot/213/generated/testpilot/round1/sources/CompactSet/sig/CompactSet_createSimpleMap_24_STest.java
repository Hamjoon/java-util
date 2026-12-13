package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSet_createSimpleMap_24_STest {

    @Test
    public void testCreateSimpleMap() {
        // Create a case‑insensitive map with insertion ordering
        CompactMap<String, Object> ciMap = CompactSet.createSimpleMap(false, 10, "insertion");
        assertNotNull("Map should not be null", ciMap);
        assertTrue("Map should be empty initially", ciMap.isEmpty());

        // Verify case‑insensitivity: same logical key should overwrite previous entry
        ciMap.put("Key", "first");
        assertEquals("Map size should be 1 after first put", 1, ciMap.size());
        assertEquals("Value for 'Key' should be 'first'", "first", ciMap.get("Key"));
        assertEquals("Value for 'key' (different case) should also be 'first'", "first", ciMap.get("key"));

        ciMap.put("key", "second");
        assertEquals("Map size should still be 1 after case‑insensitive overwrite", 1, ciMap.size());
        assertEquals("Value for 'Key' should now be 'second'", "second", ciMap.get("Key"));
        assertEquals("Value for 'key' should now be 'second'", "second", ciMap.get("key"));

        // Verify insertion ordering is preserved for distinct keys
        ciMap.clear();
        ciMap.put("b", 1);
        ciMap.put("a", 2);
        ciMap.put("c", 3);
        List<String> expectedOrder = Arrays.asList("b", "a", "c");
        List<String> actualOrder = new ArrayList<>();
        for (String k : ciMap.keySet()) {
            actualOrder.add(k);
        }
        assertEquals("Insertion order should be preserved", expectedOrder, actualOrder);

        // Create a case‑sensitive map with sorted ordering (if supported)
        CompactMap<String, Object> csMap = CompactSet.createSimpleMap(true, 5, "sorted");
        assertNotNull("Case‑sensitive map should not be null", csMap);
        csMap.put("b", 1);
        csMap.put("a", 2);
        csMap.put("c", 3);
        // Expect natural (alphabetical) ordering of keys
        List<String> sortedExpected = Arrays.asList("a", "b", "c");
        List<String> sortedActual = new ArrayList<>();
        for (String k : csMap.keySet()) {
            sortedActual.add(k);
        }
        assertEquals("Sorted ordering should be alphabetical", sortedExpected, sortedActual);
    }
}

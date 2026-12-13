package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#forEach(java.util.function.BiConsumer)}.
 */
public class CaseInsensitiveMap_forEach_22_STest {

    @Test
    public void testForEach() {
        // Arrange – create a case‑insensitive map and populate it.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 1);
        map.put("beta", 2);
        // The key "ALPHA" should replace the previous entry because the map is case‑insensitive.
        map.put("ALPHA", 3);

        // Verify the map has the expected size after the replacement.
        assertEquals("Map should contain two distinct keys (case‑insensitive)", 2, map.size());

        // Act – collect entries via forEach into a regular HashMap.
        Map<String, Integer> collected = new HashMap<>();
        map.forEach((k, v) -> collected.put(k, v));

        // Assert – the collected map must contain exactly the same entries as the original map.
        assertEquals("Collected map should have the same size as the original", map.size(), collected.size());
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            assertTrue("Collected map should contain key: " + entry.getKey(), collected.containsKey(entry.getKey()));
            assertEquals("Value for key '" + entry.getKey() + "' should match", entry.getValue(), collected.get(entry.getKey()));
        }

        // Additional check – forEach must throw NPE when a null action is supplied.
        try {
            map.forEach(null);
            fail("Expected NullPointerException when action is null");
        } catch (NullPointerException expected) {
            // Expected exception.
        }
    }
}

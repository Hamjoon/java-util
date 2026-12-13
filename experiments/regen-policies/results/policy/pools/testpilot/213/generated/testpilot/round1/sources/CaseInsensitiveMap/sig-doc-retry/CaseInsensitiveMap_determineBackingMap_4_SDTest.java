package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveMap_determineBackingMap_4_SDTest {

    /**
     * Subclass exposing the protected determineBackingMap method for testing.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {
        Map<K, V> callDetermineBackingMap(Map<K, V> source) {
            return super.determineBackingMap(source);
        }
    }

    @Test
    public void testDetermineBackingMap() {
        TestableCaseInsensitiveMap<String, String> testMap = new TestableCaseInsensitiveMap<>();

        // 1. HashMap source → should return a plain HashMap with same entries (case‑insensitive)
        Map<String, String> hashSource = new HashMap<>();
        hashSource.put("One", "1");
        hashSource.put("Two", "2");
        Map<String, String> hashResult = testMap.callDetermineBackingMap(hashSource);
        assertTrue("Result should be a HashMap", hashResult instanceof HashMap);
        assertEquals("Result should contain same size as source", hashSource.size(), hashResult.size());

        // Verify each entry is present (case‑insensitive lookup works)
        for (Map.Entry<String, String> e : hashSource.entrySet()) {
            assertEquals("Value for key '" + e.getKey() + "' should match", e.getValue(),
                    hashResult.get(e.getKey()));
        }

        // 2. LinkedHashMap source → should preserve order, thus return a LinkedHashMap
        Map<String, String> linkedSource = new LinkedHashMap<>();
        linkedSource.put("Alpha", "A");
        linkedSource.put("Beta", "B");
        Map<String, String> linkedResult = testMap.callDetermineBackingMap(linkedSource);
        assertTrue("Result should be a LinkedHashMap", linkedResult instanceof LinkedHashMap);
        assertEquals("Result should contain same size as source", linkedSource.size(), linkedResult.size());

        // Verify order is preserved (keys may be stored in lower‑case, but iteration order must match source order)
        Iterator<String> srcIter = linkedSource.keySet().iterator();
        Iterator<String> resIter = linkedResult.keySet().iterator();
        while (srcIter.hasNext() && resIter.hasNext()) {
            String srcKey = srcIter.next();
            String resKey = resIter.next();
            // The result key may be a different case, but it must correspond to the source key case‑insensitively
            assertEquals("Key order should be preserved (case‑insensitive)", srcKey.toLowerCase(),
                    resKey.toLowerCase());
            // Also verify the associated value
            assertEquals("Value for key '" + srcKey + "' should match", linkedSource.get(srcKey),
                    linkedResult.get(srcKey));
        }
        assertFalse("Both iterators should be exhausted together", srcIter.hasNext() || resIter.hasNext());

        // 3. IdentityHashMap source → should throw IllegalArgumentException
        Map<String, String> identitySource = new IdentityHashMap<>();
        identitySource.put("X", "x");
        try {
            testMap.callDetermineBackingMap(identitySource);
            fail("Expected IllegalArgumentException for IdentityHashMap source");
        } catch (IllegalArgumentException e) {
            // expected exception
            assertTrue("Exception message should mention IdentityHashMap",
                    e.getMessage() != null && e.getMessage().contains("IdentityHashMap"));
        }
    }
}

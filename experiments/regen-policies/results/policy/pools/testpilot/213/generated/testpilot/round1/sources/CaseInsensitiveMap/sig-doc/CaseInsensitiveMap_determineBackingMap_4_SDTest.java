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

        // 1. HashMap source → should return a plain HashMap with same entries
        Map<String, String> hashSource = new HashMap<>();
        hashSource.put("One", "1");
        hashSource.put("Two", "2");
        Map<String, String> hashResult = testMap.callDetermineBackingMap(hashSource);
        assertTrue("Result should be a HashMap", hashResult instanceof HashMap);
        assertEquals("Result should contain same size as source", hashSource.size(), hashResult.size());
        assertEquals("Result should contain same entries as source", hashSource, hashResult);

        // 2. LinkedHashMap source → should preserve order, thus return a LinkedHashMap
        Map<String, String> linkedSource = new LinkedHashMap<>();
        linkedSource.put("Alpha", "A");
        linkedSource.put("Beta", "B");
        Map<String, String> linkedResult = testMap.callDetermineBackingMap(linkedSource);
        assertTrue("Result should be a LinkedHashMap", linkedResult instanceof LinkedHashMap);
        // Verify order is preserved
        Iterator<String> srcIter = linkedSource.keySet().iterator();
        Iterator<String> resIter = linkedResult.keySet().iterator();
        while (srcIter.hasNext() && resIter.hasNext()) {
            assertEquals("Key order should be preserved", srcIter.next(), resIter.next());
        }
        assertEquals("Result should contain same entries as source", linkedSource, linkedResult);

        // 3. IdentityHashMap source → should throw IllegalArgumentException
        Map<String, String> identitySource = new IdentityHashMap<>();
        identitySource.put("X", "x");
        try {
            testMap.callDetermineBackingMap(identitySource);
            fail("Expected IllegalArgumentException for IdentityHashMap source");
        } catch (IllegalArgumentException e) {
            // expected exception
            assertTrue(e.getMessage().contains("IdentityHashMap"));
        }
    }
}

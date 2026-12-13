package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.*;

public class TrackingMap_informAdditionalUsage_17_SBDTest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Arrange: create a TrackingMap with an underlying HashMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Act: simulate normal usage of some keys
        map.get("a");   // should be recorded as accessed
        map.get("b");   // should be recorded as accessed

        // Prepare an additional collection of keys to be merged
        Collection<String> additional = Arrays.asList("c", "d");

        // Invoke the method under test
        map.informAdditionalUsage(additional);

        // Assert: use reflection to inspect the internal read‑keys set
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // Verify that both the originally accessed keys and the additional keys are present
        assertTrue("Read keys should contain 'a'", readKeys.contains("a"));
        assertTrue("Read keys should contain 'b'", readKeys.contains("b"));
        assertTrue("Read keys should contain 'c' (from additional)", readKeys.contains("c"));
        assertTrue("Read keys should contain 'd' (from additional)", readKeys.contains("d"));

        // Ensure no extra keys have been added
        assertEquals("Read keys size should be exactly 4", 4, readKeys.size());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TrackingMap_informAdditionalUsage_17_SBUTest {

    @Test
    public void testInformAdditionalUsage() {
        // Arrange – create a source map with a few entries and wrap it in a TrackingMap
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        TrackingMap<String, Integer> map = new TrackingMap<>(source);

        // Pre‑condition – no keys have been reported as used yet
        assertTrue("Initially keysUsed() should be empty", map.keysUsed().isEmpty());

        // Act – inform the map that keys "a" and "b" have been used
        Collection<String> firstBatch = Arrays.asList("a", "b");
        map.informAdditionalUsage(firstBatch);

        // Assert – the internal read‑keys set now contains exactly "a" and "b"
        Set<String> usedAfterFirst = map.keysUsed();
        assertEquals("Two keys should be recorded after first informAdditionalUsage", 2, usedAfterFirst.size());
        assertTrue("Recorded keys should contain 'a' and 'b'", usedAfterFirst.containsAll(firstBatch));

        // Act – inform the map that key "c" has also been used
        map.informAdditionalUsage(Collections.singleton("c"));

        // Assert – the internal read‑keys set now contains all three keys
        Set<String> usedAfterSecond = map.keysUsed();
        assertEquals("Three keys should be recorded after second informAdditionalUsage", 3, usedAfterSecond.size());
        assertTrue("Recorded keys should contain 'a', 'b', and 'c'",
                usedAfterSecond.containsAll(Arrays.asList("a", "b", "c")));
    }
}

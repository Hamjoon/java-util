package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;
import java.util.HashMap;

public class TrackingMap_keysUsed_19_SDTest {

    @Test
    public void testKeysUsed() {
        // Arrange: create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Act: access some keys via get and containsKey
        assertEquals(Integer.valueOf(1), map.get("a"));          // access "a"
        assertTrue(map.containsKey("b"));                       // access "b"
        // "c" is deliberately not accessed yet

        // Assert: keysUsed should contain only the accessed keys
        Set<String> used = map.keysUsed();
        assertEquals("Exactly two keys should be reported as used", 2, used.size());
        assertTrue("Key 'a' should be reported as used", used.contains("a"));
        assertTrue("Key 'b' should be reported as used", used.contains("b"));
        assertFalse("Key 'c' should NOT be reported as used yet", used.contains("c"));

        // Act again: now access the remaining key
        assertEquals(Integer.valueOf(3), map.get("c"));

        // Assert: keysUsed should now include all three keys
        Set<String> usedAfter = map.keysUsed();
        assertEquals("All three keys should now be reported as used", 3, usedAfter.size());
        assertTrue("Key set should contain 'a', 'b', and 'c'",
                usedAfter.containsAll(Arrays.asList("a", "b", "c")));
    }
}

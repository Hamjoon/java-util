package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage(Collection<K>)} method of {@link TrackingMap}.
 *
 * The test verifies that keys supplied via {@code informAdditionalUsage} are no longer
 * reported as "unused" by {@code getUnusedKeys()}, and that calling the method with an
 * empty collection does not affect the existing usage tracking.
 */
public class TrackingMap_informAdditionalUsage_17_STest {

    @Test
    public void testInformAdditionalUsage() {
        // Create a TrackingMap and populate it with three entries.
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Initially all keys should be reported as unused.
        Set<String> unusedBefore = map.getUnusedKeys();
        assertEquals("All keys should be unused before any usage is reported", 3, unusedBefore.size());
        assertTrue("Unused set should contain 'a'", unusedBefore.contains("a"));
        assertTrue("Unused set should contain 'b'", unusedBefore.contains("b"));
        assertTrue("Unused set should contain 'c'", unusedBefore.contains("c"));

        // Inform the map that keys 'b' and 'c' have been used elsewhere.
        map.informAdditionalUsage(Arrays.asList("b", "c"));

        // After informing additional usage, only 'a' should remain unused.
        Set<String> unusedAfter = map.getUnusedKeys();
        assertEquals("Only one key should remain unused after informing usage", 1, unusedAfter.size());
        assertTrue("Unused set should still contain 'a'", unusedAfter.contains("a"));
        assertFalse("Unused set should no longer contain 'b'", unusedAfter.contains("b"));
        assertFalse("Unused set should no longer contain 'c'", unusedAfter.contains("c"));

        // Calling informAdditionalUsage with an empty collection must not change the state.
        map.informAdditionalUsage(Collections.emptyList());
        Set<String> unusedAfterEmpty = map.getUnusedKeys();
        assertEquals("State must be unchanged after informing with an empty collection", 1, unusedAfterEmpty.size());
        assertTrue("Unused set should still contain only 'a'", unusedAfterEmpty.contains("a"));
    }
}

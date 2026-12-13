package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TrackingMap_keysUsed_19_SBDTest {

    @Test
    public void testKeysUsed() {
        // Create a TrackingMap and populate it with three entries
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // No keys have been read yet
        assertTrue("keysUsed should be empty before any read operation", map.keysUsed().isEmpty());

        // Access two keys using different read methods
        assertEquals(Integer.valueOf(1), map.get("a"));          // read via get()
        assertTrue(map.containsKey("b"));                       // read via containsKey()

        // Verify that only the accessed keys are reported
        Set<String> usedAfterFirstReads = map.keysUsed();
        assertEquals("Exactly two keys should be reported as used", 2, usedAfterFirstReads.size());
        assertThat("keysUsed should contain 'a' and 'b' after reads", usedAfterFirstReads,
                containsInAnyOrder("a", "b"));
        assertFalse("keysUsed should not contain 'c' before it is accessed", usedAfterFirstReads.contains("c"));

        // Access the third key
        assertEquals(Integer.valueOf(3), map.get("c"));

        // Verify that the set now includes the newly accessed key
        Set<String> usedAfterAllReads = map.keysUsed();
        assertEquals("All three keys should now be reported as used", 3, usedAfterAllReads.size());
        assertThat("keysUsed should contain 'a', 'b', and 'c' after all reads", usedAfterAllReads,
                containsInAnyOrder("a", "b", "c"));
    }
}

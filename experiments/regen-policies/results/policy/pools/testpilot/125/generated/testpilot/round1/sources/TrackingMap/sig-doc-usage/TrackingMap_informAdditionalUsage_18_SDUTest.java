package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage(TrackingMap)} method of {@link TrackingMap}.
 */
public class TrackingMap_informAdditionalUsage_18_SDUTest {

    @Test
    public void testInformAdditionalUsage() {
        // ----- arrange -------------------------------------------------------
        // source maps with distinct keys
        Map<String, Integer> source1 = new HashMap<>();
        source1.put("a", 1);
        source1.put("b", 2);

        Map<String, Integer> source2 = new HashMap<>();
        source2.put("c", 3);
        source2.put("d", 4);

        // wrap the source maps with TrackingMap
        TrackingMap<String, Integer> map1 = new TrackingMap<>(source1);
        TrackingMap<String, Integer> map2 = new TrackingMap<>(source2);

        // access a subset of keys to mark them as "used"
        assertEquals(Integer.valueOf(1), map1.get("a"));
        assertEquals(Integer.valueOf(3), map2.get("c"));
        assertEquals(Integer.valueOf(4), map2.get("d"));

        // verify the initial used‑key sets
        Set<String> used1Before = map1.keysUsed();
        Set<String> used2Before = map2.keysUsed();

        assertThat(used1Before, Matchers.containsInAnyOrder("a"));
        assertThat(used2Before, Matchers.containsInAnyOrder("c", "d"));

        // ----- act -----------------------------------------------------------
        // merge the usage information from map2 into map1
        map1.informAdditionalUsage(map2);

        // ----- assert --------------------------------------------------------
        // map1 should now contain its own used keys plus those from map2
        Set<String> used1After = map1.keysUsed();
        assertThat(used1After, Matchers.containsInAnyOrder("a", "c", "d"));

        // map2's usage information must remain unchanged
        Set<String> used2After = map2.keysUsed();
        assertThat(used2After, Matchers.containsInAnyOrder("c", "d"));

        // a key that was never accessed should not appear in the merged set
        assertFalse("Key 'b' was never accessed, so it must not be reported as used",
                used1After.contains("b"));
    }
}

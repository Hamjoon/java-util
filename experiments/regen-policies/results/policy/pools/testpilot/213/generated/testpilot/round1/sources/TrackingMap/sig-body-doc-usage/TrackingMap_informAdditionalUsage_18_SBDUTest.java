package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TrackingMap_informAdditionalUsage_18_SBDUTest {

    @Test
    public void testInformAdditionalUsage() {
        // ----- Set up first tracking map and record a usage -----
        Map<String, Integer> source1 = new HashMap<>();
        source1.put("a", 1);
        source1.put("b", 2);
        TrackingMap<String, Integer> map1 = new TrackingMap<>(source1);
        // Access a key so it is recorded as used
        map1.get("a");
        assertEquals(Collections.singleton("a"), map1.keysUsed());

        // ----- Set up second tracking map and record two usages -----
        Map<String, Integer> source2 = new HashMap<>();
        source2.put("c", 3);
        source2.put("d", 4);
        TrackingMap<String, Integer> map2 = new TrackingMap<>(source2);
        // Access two keys
        map2.get("c");
        map2.get("d");
        assertEquals(new HashSet<>(Arrays.asList("c", "d")), map2.keysUsed());

        // ----- Merge usage patterns -----
        map1.informAdditionalUsage(map2);

        // Expected: map1 now knows about its own used key ("a") plus the keys used in map2 ("c","d")
        Set<String> expectedUnion = new HashSet<>(Arrays.asList("a", "c", "d"));
        assertEquals(expectedUnion, map1.keysUsed());

        // Ensure the second map's usage set is unchanged after the merge
        assertEquals(new HashSet<>(Arrays.asList("c", "d")), map2.keysUsed());
    }
}

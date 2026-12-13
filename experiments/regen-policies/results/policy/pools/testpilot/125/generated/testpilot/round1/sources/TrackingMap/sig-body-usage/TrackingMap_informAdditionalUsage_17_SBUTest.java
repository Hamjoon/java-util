package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class TrackingMap_informAdditionalUsage_17_SBUTest {

    @Test
    public void testInformAdditionalUsage() {
        // ----- arrange -------------------------------------------------------
        // underlying map with a few entries
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        source.put("d", 4);

        // create the tracking map wrapper
        TrackingMap<String, Integer> map = new TrackingMap<>(source);

        // simulate normal usage: access two keys
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));

        // verify that the tracking map recorded those accesses
        Set<String> initiallyUsed = map.keysUsed();
        assertThat(initiallyUsed, containsInAnyOrder("a", "b"));

        // collection that represents additional usage (including a duplicate)
        Collection<String> additional = Arrays.asList("c", "d", "a");

        // ----- act -----------------------------------------------------------
        // merge the additional usage into the tracking map
        map.informAdditionalUsage(additional);

        // ----- assert --------------------------------------------------------
        // the resulting set of used keys should be the union of the two sets
        Set<String> expected = new HashSet<>(Arrays.asList("a", "b", "c", "d"));
        Set<String> afterMerge = map.keysUsed();

        assertEquals("keysUsed should contain the union of original and additional keys",
                     expected, afterMerge);
    }
}

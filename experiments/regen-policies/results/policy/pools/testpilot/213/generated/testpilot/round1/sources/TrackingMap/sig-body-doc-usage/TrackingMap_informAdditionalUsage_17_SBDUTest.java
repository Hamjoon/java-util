package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class TrackingMap_informAdditionalUsage_17_SBDUTest {

    @Test
    public void testInformAdditionalUsage() {
        // Prepare a source map with a few entries
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);

        // Create the TrackingMap wrapping the source map
        TrackingMap<String, Integer> tm = new TrackingMap<>(source);

        // Initially no keys have been accessed
        assertTrue("Initially the set of accessed keys should be empty", tm.keysUsed().isEmpty());

        // Inform additional usage with a collection containing two keys
        Collection<String> additional1 = Arrays.asList("b", "c");
        tm.informAdditionalUsage(additional1);

        // The accessed‑keys set should now contain exactly those two keys
        assertThat("After first informAdditionalUsage the accessed keys are incorrect",
                tm.keysUsed(),
                Matchers.containsInAnyOrder("b", "c"));

        // Inform additional usage again, this time with an overlapping key and a new one
        Collection<String> additional2 = Arrays.asList("c", "a");
        tm.informAdditionalUsage(additional2);

        // The set should now contain all three distinct keys, without duplicates
        assertThat("After second informAdditionalUsage the accessed keys are incorrect",
                tm.keysUsed(),
                Matchers.containsInAnyOrder("a", "b", "c"));

        // Inform with an empty collection – the set should remain unchanged
        tm.informAdditionalUsage(Collections.emptyList());
        assertThat("Empty collection should not modify the accessed keys set",
                tm.keysUsed(),
                Matchers.containsInAnyOrder("a", "b", "c"));
    }
}

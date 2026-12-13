package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code toString()} implementation of {@link TrackingMap}.
 */
public class TrackingMap_toString_10_STest {

    @Test
    public void testToString() {
        // Create a TrackingMap and populate it with a few entries.
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(new HashMap<>());
        trackingMap.put("alpha", 1);
        trackingMap.put("beta", 2);
        trackingMap.put("gamma", 3);

        // The string representation should contain each key‑value pair.
        String firstString = trackingMap.toString();
        assertThat(firstString, Matchers.allOf(
                Matchers.containsString("alpha=1"),
                Matchers.containsString("beta=2"),
                Matchers.containsString("gamma=3")
        ));

        // Remove one entry and verify that the removed entry no longer appears,
        // while the remaining entries are still present.
        trackingMap.remove("beta");
        String secondString = trackingMap.toString();
        assertThat(secondString, Matchers.allOf(
                Matchers.containsString("alpha=1"),
                Matchers.containsString("gamma=3"),
                Matchers.not(Matchers.containsString("beta=2"))
        ));

        // As a sanity check, ensure that the result is consistent with a plain HashMap
        // containing the same remaining entries.
        Map<String, Integer> reference = new HashMap<>();
        reference.put("alpha", 1);
        reference.put("gamma", 3);
        assertEquals(reference.toString(), secondString);
    }
}

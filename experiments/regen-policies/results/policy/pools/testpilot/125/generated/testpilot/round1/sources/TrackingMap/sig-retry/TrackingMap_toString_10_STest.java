package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;

/**
 * Tests the {@link TrackingMap#toString()} implementation.
 */
public class TrackingMap_toString_10_STest {

    @Test
    public void testToString() {
        // Create a TrackingMap and populate it with a few entries.
        // TrackingMap does not have a no‑arg constructor, so we initialise it with an empty backing map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Verify that toString returns a non‑null string containing the entries.
        String representation = map.toString();
        assertNotNull("toString() should not return null", representation);
        assertThat("Representation should contain the first entry",
                representation, Matchers.containsString("alpha=1"));
        assertThat("Representation should contain the second entry",
                representation, Matchers.containsString("beta=2"));
        assertThat("Representation should contain the third entry",
                representation, Matchers.containsString("gamma=3"));

        // Modify the map and ensure the new representation reflects the change.
        map.remove("beta");
        map.put("delta", 4);
        String updated = map.toString();

        assertThat("Updated representation should no longer contain the removed entry",
                updated, Matchers.not(Matchers.containsString("beta=2")));
        assertThat("Updated representation should contain the newly added entry",
                updated, Matchers.containsString("delta=4"));
    }
}

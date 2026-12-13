package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the {@link TrackingMap#toString()} implementation.
 */
public class TrackingMap_toString_10_SBTest {

    @Test
    public void testToString() {
        // Create a TrackingMap and populate it with known entries.
        TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", "1");
        map.put("beta", "2");

        // Verify that the string representation contains both entries.
        String representation = map.toString();
        assertThat(representation, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("alpha=1"),
                Matchers.containsString("beta=2")
        ));

        // Modify the map and ensure the representation reflects the change.
        map.remove("alpha");
        String afterRemoval = map.toString();
        assertThat(afterRemoval, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.not(Matchers.containsString("alpha=1")),
                Matchers.containsString("beta=2")
        ));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TrackingMap_toString_10_SBUTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        TrackingMap<String, Integer> emptyMap = new TrackingMap<String, Integer>();
        assertEquals("{}", emptyMap.toString());

        // Populate the map with a few entries
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        String result = map.toString();

        // Basic structural checks
        assertTrue("Result should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));

        // Verify that each entry appears in the string representation (order is not guaranteed)
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha=10"),
                Matchers.containsString("beta=20"),
                Matchers.containsString("gamma=30")
        ));
    }
}

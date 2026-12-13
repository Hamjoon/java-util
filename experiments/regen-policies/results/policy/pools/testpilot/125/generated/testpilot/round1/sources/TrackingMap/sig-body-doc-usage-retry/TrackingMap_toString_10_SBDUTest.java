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
public class TrackingMap_toString_10_SBDUTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        assertEquals("{}", map.toString());

        // Populate the map with two entries
        map.put("a", 1);
        map.put("b", 2);
        String result = map.toString();

        // Basic format checks
        assertTrue("Result should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));

        // Verify that both entries appear (order is not guaranteed)
        assertThat(result, Matchers.allOf(
                Matchers.containsString("a=1"),
                Matchers.containsString("b=2")
        ));

        // Verify that there is exactly one comma separating the two entries
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("There should be exactly one comma separating the two entries", 1, commaCount);
    }
}

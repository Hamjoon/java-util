package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;

public class TrackingMap_toString_10_SBDTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        TrackingMap<String, Integer> emptyMap = new TrackingMap<>(new HashMap<>());
        assertEquals("{}", emptyMap.toString());

        // Populate map with known entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 10);
        map.put("beta", 20);

        String result = map.toString();

        // The string representation must contain both entries
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha=10"),
                Matchers.containsString("beta=20")
        ));

        // It should also be wrapped in braces like a normal Map.toString()
        assertTrue("Result should start with '{' and end with '}'",
                result.startsWith("{") && result.endsWith("}"));
    }
}

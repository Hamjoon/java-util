package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;

public class TrackingMap_toString_10_SDTest {

    @Test
    public void testToString() {
        // Empty map should produce an empty representation
        TrackingMap<String, Integer> emptyMap = new TrackingMap<>(new HashMap<>());
        assertEquals("{}", emptyMap.toString());

        // Populate the map with a few entries
        emptyMap.put("a", 1);
        emptyMap.put("b", 2);
        emptyMap.put("c", 3);

        String representation = emptyMap.toString();

        // The string should start with '{' and end with '}'
        assertTrue("String should start with '{' and end with '}'",
                representation.startsWith("{") && representation.endsWith("}"));

        // It should contain each key‑value pair in the usual map format
        assertThat(representation, Matchers.allOf(
                Matchers.containsString("a=1"),
                Matchers.containsString("b=2"),
                Matchers.containsString("c=3")
        ));
    }
}

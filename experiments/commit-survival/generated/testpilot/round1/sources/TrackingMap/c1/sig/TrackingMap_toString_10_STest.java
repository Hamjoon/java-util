package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TrackingMap_toString_10_STest {

    @Test
    public void testToString() {
        // Empty map should produce the standard empty map representation
        TrackingMap<String, Integer> map = new TrackingMap<>();
        assertEquals("{}", map.toString());

        // Add a single entry and verify its presence in the string
        map.put("x", 10);
        assertThat(map.toString(), Matchers.containsString("x=10"));

        // Add a second entry and verify both entries appear
        map.put("y", 20);
        String s = map.toString();
        assertThat(s, Matchers.allOf(
                Matchers.containsString("x=10"),
                Matchers.containsString("y=20")
        ));

        // Clear the map and ensure the string reverts to empty representation
        map.clear();
        assertEquals("{}", map.toString());
    }
}

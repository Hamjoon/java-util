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
public class TrackingMap_toString_10_SBTest {

    @Test
    public void testToString() {
        // TrackingMap does not have a no‑arg constructor, so we supply an underlying map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map.
        map.put("one", 1);
        map.put("two", 2);

        // Verify that the string representation looks like a normal map.
        String representation = map.toString();
        assertThat(representation, Matchers.startsWith("{"));
        assertThat(representation, Matchers.endsWith("}"));
        assertThat(representation, Matchers.containsString("one=1"));
        assertThat(representation, Matchers.containsString("two=2"));

        // Modify the map and ensure the string reflects the change.
        map.remove("one");
        String afterRemoval = map.toString();
        assertThat(afterRemoval, Matchers.not(Matchers.containsString("one=1")));
        assertThat(afterRemoval, Matchers.containsString("two=2"));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;   // needed for the constructor argument

public class TrackingMap_toString_10_SDTest {

    @Test
    public void testToString() {
        // TrackingMap does not have a no‑arg constructor, so we supply an empty backing map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map with a few entries
        map.put("alpha", 10);
        map.put("beta", 20);

        // Verify the map contains the expected entries
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        assertEquals(Integer.valueOf(20), map.get("beta"));

        // Obtain the string representation
        String result = map.toString();

        // Basic sanity checks
        assertNotNull("toString should not return null", result);
        assertThat(result, Matchers.containsString("alpha=10"));
        assertThat(result, Matchers.containsString("beta=20"));
        // The representation should look like a map (contain braces)
        assertThat(result, Matchers.containsString("{"));
        assertThat(result, Matchers.containsString("}"));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

public class MapUtilities_mapOf_7_SBTest {

    @Test
    public void testMapOf() {
        // Obtain the map from the utility method
        Map<String, Integer> map = MapUtilities.mapOf();

        // Basic sanity checks
        assertNotNull("map should not be null", map);
        assertTrue("map should be empty", map.isEmpty());
        assertEquals("map size should be 0", 0, map.size());

        // Verify that the returned map is an unmodifiable view
        try {
            map.put("key", 1);
            fail("Expected UnsupportedOperationException when modifying the map");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // The concrete class should be the unmodifiable map wrapper from Collections
        assertThat("map should be an unmodifiable map",
                map.getClass().getName(),
                Matchers.containsString("UnmodifiableMap"));

        // Ensure that the map still reports correct behavior after the failed mutation attempt
        assertTrue("map should still be empty after failed put", map.isEmpty());
    }
}

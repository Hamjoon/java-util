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
        // Create a TrackingMap and populate it with a few entries.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);

        // Verify that toString reflects the internal map's contents.
        String first = map.toString();
        assertNotNull("toString should not return null", first);
        assertThat("toString should contain both entries",
                first,
                Matchers.allOf(
                        Matchers.containsString("one=1"),
                        Matchers.containsString("two=2")
                ));

        // Modify the map and ensure the string representation updates accordingly.
        map.remove("one");
        String second = map.toString();
        assertNotNull("toString after removal should not be null", second);
        assertThat("Removed entry should no longer appear",
                second,
                Matchers.not(Matchers.containsString("one=1")));
        assertThat("Remaining entry should still appear",
                second,
                Matchers.containsString("two=2"));
    }
}

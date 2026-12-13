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
public class TrackingMap_toString_10_SBDTest {

    @Test
    public void testToString() {
        // Arrange: create a TrackingMap and populate it with known entries.
        // TrackingMap does not have a no‑arg constructor, so we delegate to a
        // regular HashMap instance and let TrackingMap wrap it.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);

        // Act: obtain the string representation.
        String result = map.toString();

        // Assert: the result should look like a normal Map.toString()
        // (i.e., start with '{', end with '}', and contain each entry).
        assertTrue("String should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));
        assertThat(result, Matchers.allOf(
                Matchers.containsString("one=1"),
                Matchers.containsString("two=2")
        ));
    }
}

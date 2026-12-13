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
public class TrackingMap_toString_10_SDUTest {

    @Test
    public void testToString() {
        // ---- non‑empty map -------------------------------------------------
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        String result = map.toString();

        // The exact ordering of entries in a map's toString is not guaranteed,
        // therefore we only assert that each expected key/value pair appears
        // somewhere in the string, and that the string looks like a map.
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("alpha=10"),
                Matchers.containsString("beta=20"),
                Matchers.containsString("gamma=30")
        ));

        // ---- empty map -----------------------------------------------------
        TrackingMap<String, String> empty = new TrackingMap<>(new HashMap<>());
        assertEquals("{}", empty.toString());

        // ---- map with null key/value ----------------------------------------
        TrackingMap<String, String> withNulls = new TrackingMap<>(new HashMap<>());
        withNulls.put(null, "value");
        withNulls.put("key", null);
        String nullResult = withNulls.toString();

        // Verify that the null key and null value are represented as "null"
        assertThat(nullResult, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("null=value"),
                Matchers.containsString("key=null")
        ));
    }
}

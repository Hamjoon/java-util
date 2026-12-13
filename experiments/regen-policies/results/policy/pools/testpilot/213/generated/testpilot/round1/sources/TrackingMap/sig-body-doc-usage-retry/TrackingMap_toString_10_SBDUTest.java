package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#toString()}.
 */
public class TrackingMap_toString_10_SBDUTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        assertEquals("{}", tm.toString());

        // Populate the map
        tm.put("alpha", 1);
        tm.put("beta", 2);
        tm.put("gamma", 3);

        // Build an equivalent plain HashMap for reference
        Map<String, Integer> reference = new HashMap<>();
        reference.put("alpha", 1);
        reference.put("beta", 2);
        reference.put("gamma", 3);

        // The string representation should match that of a normal HashMap with the same entries
        assertEquals(reference.toString(), tm.toString());

        // Verify that the string contains each key‑value pair and proper delimiters
        String s = tm.toString();
        assertThat(s, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("alpha=1"),
                Matchers.containsString("beta=2"),
                Matchers.containsString("gamma=3")
        ));

        // Remove an entry and ensure the representation updates accordingly
        tm.remove("beta");
        reference.remove("beta");
        assertEquals(reference.toString(), tm.toString());
        assertThat(tm.toString(), Matchers.not(Matchers.containsString("beta=2")));
    }
}

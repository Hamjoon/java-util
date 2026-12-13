package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link TrackingMap#toString()} implementation.
 * The test does not depend on the exact formatting of the string,
 * but verifies that the string representation contains the class name
 * and the key/value pairs that have been added or removed.
 */
public class TrackingMap_toString_10_SUTest {

    @Test
    public void testToString() {
        // Create a fresh TrackingMap and populate it with two entries.
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        map.put("alpha", 10);
        map.put("beta", 20);

        // The string representation should contain the class name and the entries.
        String first = map.toString();
        assertThat(first, Matchers.allOf(
                Matchers.containsString("TrackingMap"),
                Matchers.containsString("alpha=10"),
                Matchers.containsString("beta=20")
        ));

        // Remove one entry – the toString output should reflect that the key is no longer present
        // in the current map view while still mentioning the key (as part of the tracking info).
        map.remove("alpha");
        String second = map.toString();

        // The removed key should no longer appear as a current entry.
        assertThat(second, Matchers.not(Matchers.containsString("alpha=10")));

        // The remaining entry must still be present.
        assertThat(second, Matchers.containsString("beta=20"));

        // The tracking information should still mention the removed key in some form.
        // We only assert that the key name appears somewhere (the exact format is implementation‑dependent).
        assertThat(second, Matchers.containsString("alpha"));
    }
}

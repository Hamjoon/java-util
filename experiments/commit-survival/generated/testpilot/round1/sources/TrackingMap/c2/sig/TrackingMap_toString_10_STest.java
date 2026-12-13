// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TrackingMap_toString_10_STest {

    @Test
    public void testToString() {
        // Create an empty TrackingMap and verify its string representation.
        TrackingMap<String, Integer> map = new TrackingMap<>();
        assertEquals("{}", map.toString());

        // Add two entries.
        map.put("alpha", 10);
        map.put("beta", 20);
        String s = map.toString();

        // Verify the format contains both entries and proper braces.
        assertThat(s, allOf(startsWith("{"), endsWith("}")));
        assertThat(s, containsString("alpha=10"));
        assertThat(s, containsString("beta=20"));

        // There should be exactly one comma separating the two entries.
        int commaCount = s.length() - s.replace(",", "").length();
        assertEquals(1, commaCount);

        // Remove one entry and verify the string updates accordingly.
        map.remove("alpha");
        String s2 = map.toString();
        assertThat(s2, not(containsString("alpha=10")));
        assertThat(s2, containsString("beta=20"));
        assertEquals("{beta=20}", s2);
    }
}

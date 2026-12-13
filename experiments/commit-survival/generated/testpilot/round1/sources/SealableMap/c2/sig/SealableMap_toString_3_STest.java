package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SealableMap_toString_3_STest {

    @Test
    public void testToString() {
        // Create a SealableMap and populate it with a couple of entries
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("alpha", 10);
        map.put("beta", 20);

        // Verify the basic toString representation contains the entries
        String beforeSeal = map.toString();
        assertNotNull(beforeSeal);
        assertTrue("String should start with '{'", beforeSeal.startsWith("{"));
        assertThat(beforeSeal, Matchers.allOf(
                Matchers.containsString("alpha=10"),
                Matchers.containsString("beta=20")
        ));

        // Seal the map and verify that toString still contains the entries
        map.seal();
        String afterSeal = map.toString();
        assertNotNull(afterSeal);
        assertThat(afterSeal, Matchers.allOf(
                Matchers.containsString("alpha=10"),
                Matchers.containsString("beta=20")
        ));

        // If the implementation adds a "sealed" marker, ensure it appears after the map contents
        if (afterSeal.contains("sealed")) {
            // Simple pattern: anything, then a map representation, then anything, then the word "sealed"
            assertTrue("Sealed indicator should appear after the map contents",
                    afterSeal.matches(".*\\{.*\\}.*sealed.*"));
        }
    }
}

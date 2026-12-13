package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link SealableMap#toString()}.
 *
 * The original test failed to compile because:
 *   1. {@code SealableMap} in this version is not a generic class, so the diamond operator
 *      cannot infer type arguments.
 *   2. The {@code seal()} method is defined in the {@code Sealable} interface, not directly
 *      on the raw {@code SealableMap} type.  To invoke it we cast the map to {@code Sealable}.
 *
 * This version uses the raw type for the map and calls {@code seal()} via the {@code Sealable}
 * interface, allowing the test to compile and run against the library implementation.
 */
public class SealableMap_toString_3_STest {

    @Test
    public void testToString() {
        // Create a SealableMap (raw type) and populate it with a couple of entries
        SealableMap map = new SealableMap();
        map.put("alpha", 10);
        map.put("beta", 20);

        // Verify the basic toString representation contains the entries
        String beforeSeal = map.toString();
        assertNotNull("toString() should not return null", beforeSeal);
        assertTrue("String should start with '{'", beforeSeal.startsWith("{"));
        assertThat(beforeSeal, Matchers.allOf(
                Matchers.containsString("alpha=10"),
                Matchers.containsString("beta=20")
        ));

        // Seal the map via the Sealable interface and verify that toString still contains the entries
        ((Sealable) map).seal();
        String afterSeal = map.toString();
        assertNotNull("toString() after sealing should not return null", afterSeal);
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

package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#getMapStructureString(Map)}.
 */
public class MapUtilities_getMapStructureString_10_SDTest {

    @Test
    public void testGetMapStructureString() {
        // --------------------------------------------------------------------
        // 1. Simple non‑empty map – verify that the returned string contains
        //    the map implementation name and the key/value pairs.
        // --------------------------------------------------------------------
        Map<String, Integer> simple = new HashMap<>();
        simple.put("one", 1);
        simple.put("two", 2);

        String simpleResult = MapUtilities.getMapStructureString(simple);
        assertNotNull("Result must not be null", simpleResult);
        // The exact format is implementation‑dependent, but we can assert
        // that the string mentions the concrete class and the entries.
        assertThat(simpleResult, Matchers.containsString("HashMap"));
        assertThat(simpleResult, Matchers.containsString("one"));
        assertThat(simpleResult, Matchers.containsString("1"));
        assertThat(simpleResult, Matchers.containsString("two"));
        assertThat(simpleResult, Matchers.containsString("2"));

        // --------------------------------------------------------------------
        // 2. Map that contains a circular reference – the utility should
        //    recognise the cycle and include an indicator such as
        //    "(circular reference)" in the output.
        // --------------------------------------------------------------------
        Map<String, Object> circular = new HashMap<>();
        circular.put("self", circular);   // direct self‑reference

        String circularResult = MapUtilities.getMapStructureString(circular);
        assertNotNull("Result for circular map must not be null", circularResult);
        // Look for a hint that a circular reference was detected.
        // The exact wording is not guaranteed; we accept any of the common
        // phrases used by the implementation.
        assertThat(circularResult,
                Matchers.anyOf(
                        Matchers.containsString("circular"),
                        Matchers.containsString("Circular"),
                        Matchers.containsString("self-reference")
                ));
    }
}

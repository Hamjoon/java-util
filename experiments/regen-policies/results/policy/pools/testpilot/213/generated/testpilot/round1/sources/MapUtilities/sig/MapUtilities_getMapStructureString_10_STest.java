package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link MapUtilities#getMapStructureString(Map)}.
 */
public class MapUtilities_getMapStructureString_10_STest {

    @Test
    public void testGetMapStructureString() {
        // Build a nested map with a variety of value types
        Map<String, Object> innerMap = new LinkedHashMap<>();
        innerMap.put("innerKey", Boolean.TRUE);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("int", Integer.valueOf(42));
        map.put("list", Arrays.asList("a", "b"));
        map.put("innerMap", innerMap);

        // Invoke the method under test
        String result = MapUtilities.getMapStructureString(map);

        // Basic sanity checks
        assertNotNull("Result should never be null", result);
        assertThat("Result should contain the top‑level key 'int'",
                result, Matchers.containsString("int"));
        assertThat("Result should mention the Integer class",
                result, Matchers.containsString("java.lang.Integer"));
        assertThat("Result should contain the top‑level key 'list'",
                result, Matchers.containsString("list"));
        // The concrete list implementation used by Arrays.asList is a private class;
        // we only assert that a List type appears in the description.
        assertThat("Result should mention a List type",
                result, Matchers.containsString("java.util.List"));
        assertThat("Result should contain the nested map key 'innerMap'",
                result, Matchers.containsString("innerMap"));
        assertThat("Result should contain the inner map's key 'innerKey'",
                result, Matchers.containsString("innerKey"));
        assertThat("Result should mention the Boolean class",
                result, Matchers.containsString("java.lang.Boolean"));

        // Verify that an empty map yields a sensible (non‑null, non‑exception) representation
        String emptyResult = MapUtilities.getMapStructureString(Collections.emptyMap());
        assertNotNull("Empty map result should not be null", emptyResult);
        // Accept a few reasonable empty representations
        assertThat("Empty map representation should be empty or a pair of braces/brackets",
                emptyResult.trim(),
                Matchers.anyOf(
                        Matchers.equalTo("{}"),
                        Matchers.equalTo("[]"),
                        Matchers.equalTo("")
                ));
    }
}

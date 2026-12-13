package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;
import java.util.Collections;

/**
 * Tests for {@link MapUtilities#mapOf()}.
 */
public class MapUtilities_mapOf_7_SBDTest {

    @Test
    public void testMapOf() {
        // Obtain the map from the utility method
        Map<String, Integer> map = MapUtilities.mapOf();

        // The map should be empty
        assertTrue("Map should be empty", map.isEmpty());

        // The map should be unmodifiable – any mutating operation must throw
        try {
            map.put("key", 1);
            fail("Expected UnsupportedOperationException when calling put on an unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            map.remove("key");
            fail("Expected UnsupportedOperationException when calling remove on an unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            map.clear();
            fail("Expected UnsupportedOperationException when calling clear on an unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The map should be an instance of the JDK's unmodifiable map wrapper
        assertThat("Map should be an unmodifiable view", map,
                Matchers.instanceOf(Collections.unmodifiableMap(Collections.emptyMap()).getClass()));

        // Accessing a non‑existent key should return null (standard Map contract)
        assertNull("Getting a missing key should return null", map.get("missing"));
    }
}

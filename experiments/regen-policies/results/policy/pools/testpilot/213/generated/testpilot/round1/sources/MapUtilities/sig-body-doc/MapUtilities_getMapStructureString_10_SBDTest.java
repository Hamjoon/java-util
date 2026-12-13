package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.NavigableMap;

/**
 * Tests for {@link MapUtilities#getMapStructureString(Map)}.
 */
public class MapUtilities_getMapStructureString_10_SBDTest {

    /**
     * Verifies the string representation for a variety of map structures,
     * including null, plain maps, NavigableMap, wrapper maps and a cyclic wrapper.
     */
    @Test
    public void testGetMapStructureString() {
        // 1. null map
        assertThat(MapUtilities.getMapStructureString(null), is("null"));

        // 2. plain HashMap
        Map<String, String> hash = new HashMap<>();
        assertThat(MapUtilities.getMapStructureString(hash), is("HashMap"));

        // 3. NavigableMap (TreeMap) – should show the NavigableMap marker
        NavigableMap<String, String> tree = new TreeMap<>();
        assertThat(MapUtilities.getMapStructureString(tree), is("TreeMap(NavigableMap)"));

        // 4. CaseInsensitiveMap wrapper around a HashMap
        // Assuming the library provides a public constructor that accepts the wrapped map.
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(new HashMap<>());
        assertThat(MapUtilities.getMapStructureString(ciMap),
                is("CaseInsensitiveMap -> HashMap"));

        // 5. TrackingMap wrapper around a HashMap
        TrackingMap<String, String> trackingMap = new TrackingMap<>(new HashMap<>());
        assertThat(MapUtilities.getMapStructureString(trackingMap),
                is("TrackingMap -> HashMap"));

        // 6. Nested wrappers: TrackingMap -> CaseInsensitiveMap -> HashMap
        CaseInsensitiveMap<String, String> innerCi = new CaseInsensitiveMap<>(new HashMap<>());
        TrackingMap<String, String> outerTracking = new TrackingMap<>(innerCi);
        assertThat(MapUtilities.getMapStructureString(outerTracking),
                is("TrackingMap -> CaseInsensitiveMap -> HashMap"));

        // 7. Cycle detection: a TrackingMap that wraps itself.
        TrackingMap<String, String> cyclic = new TrackingMap<>(null) {
            @Override
            public Map<String, String> getWrappedMap() {
                // Return itself to create a cycle.
                return this;
            }
        };
        // Expected: first "TrackingMap", then detection of the cycle.
        assertThat(MapUtilities.getMapStructureString(cyclic),
                is("TrackingMap -> CYCLE -> TrackingMap"));
    }
}

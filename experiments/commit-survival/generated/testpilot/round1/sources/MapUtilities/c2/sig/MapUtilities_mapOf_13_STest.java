package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;

/**
 * Tests for {@link MapUtilities#mapOf(Object, Object, Object, Object, Object, Object, Object, Object, Object, Object, Object, Object)}.
 */
public class MapUtilities_mapOf_13_STest {

    @Test
    public void testMapOf() {
        // Normal case – six distinct keys
        Map<String, Integer> normal = MapUtilities.mapOf(
                "a", 1,
                "b", 2,
                "c", 3,
                "d", 4,
                "e", 5,
                "f", 6);

        assertEquals("Map should contain six entries", 6, normal.size());
        assertThat(normal, Matchers.hasEntry("a", 1));
        assertThat(normal, Matchers.hasEntry("b", 2));
        assertThat(normal, Matchers.hasEntry("c", 3));
        assertThat(normal, Matchers.hasEntry("d", 4));
        assertThat(normal, Matchers.hasEntry("e", 5));
        assertThat(normal, Matchers.hasEntry("f", 6));

        // Duplicate‑key case – later values should win and map size should reflect unique keys only
        Map<String, Integer> dup = MapUtilities.mapOf(
                "x", 1,
                "y", 2,
                "x", 3,   // duplicate key, later value should replace the first
                "z", 4,
                "y", 5,   // duplicate key, later value should replace the first
                "w", 6);

        // Expected unique keys: x, y, z, w
        assertEquals("Map should contain four unique entries after duplicates are collapsed", 4, dup.size());
        assertThat(dup, Matchers.hasEntry("x", 3)); // last value for "x"
        assertThat(dup, Matchers.hasEntry("y", 5)); // last value for "y"
        assertThat(dup, Matchers.hasEntry("z", 4));
        assertThat(dup, Matchers.hasEntry("w", 6));
    }
}

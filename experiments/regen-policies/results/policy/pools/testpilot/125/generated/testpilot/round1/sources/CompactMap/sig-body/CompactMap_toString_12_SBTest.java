package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link CompactMap}.
 * The method delegates to {@code MapUtilities.mapToString(this)} which
 * produces a standard map representation such as {@code {key=value, ...}}.
 */
public class CompactMap_toString_12_SBTest {

    @Test
    public void testToString() {
        // ----- non‑empty map -------------------------------------------------
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 10);
        map.put("beta", 20);

        String result = map.toString();

        // Basic structural checks
        assertThat(result, Matchers.startsWith("{"));
        assertThat(result, Matchers.endsWith("}"));
        // Both entries must appear (order is not guaranteed)
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha=10"),
                Matchers.containsString("beta=20"),
                Matchers.containsString(", ")
        ));

        // ----- empty map ----------------------------------------------------
        CompactMap<Object, Object> empty = new CompactMap<>();
        assertEquals("{}", empty.toString());
    }
}

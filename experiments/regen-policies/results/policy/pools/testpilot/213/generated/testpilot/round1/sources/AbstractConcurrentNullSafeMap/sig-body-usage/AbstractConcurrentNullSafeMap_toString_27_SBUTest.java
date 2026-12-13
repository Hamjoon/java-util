package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SBUTest {

    @Test
    public void testToString() {
        // --------------------------------------------------------------------
        // 1. Empty map – should produce the canonical empty‑map representation.
        // --------------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, Integer> emptyMap = new ConcurrentNullSafeHashMap<>();
        assertEquals("{}", emptyMap.toString());

        // --------------------------------------------------------------------
        // 2. Map with a few entries – verify format and content.
        // --------------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();
        map.put("a", 1);
        map.put("b", 2);

        String result = map.toString();

        // Basic structural checks
        assertThat(result, Matchers.startsWith("{"));
        assertThat(result, Matchers.endsWith("}"));

        // Content checks – order is not guaranteed, so we only assert presence.
        assertThat(result, Matchers.containsString("a=1"));
        assertThat(result, Matchers.containsString("b=2"));

        // There should be exactly one comma separating the two entries.
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("Expected exactly one comma between two entries", 1, commaCount);
    }
}

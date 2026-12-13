package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveMap#forEach(java.util.function.BiConsumer)}.
 */
public class CaseInsensitiveMap_forEach_22_SBDUTest {

    @Test
    public void testForEach() {
        // --------------------------------------------------------------------
        // Scenario 1 – normal iteration preserving original key case
        // --------------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Apple", 1);
        map.put("banana", 2);
        map.put("CHERRY", 3);

        List<String> entries = new ArrayList<>();
        map.forEach((k, v) -> entries.add(k + "=" + v));

        // The map is case‑insensitive, but the original key strings must be
        // passed to the consumer unchanged.
        assertThat(entries, Matchers.containsInAnyOrder(
                "Apple=1",
                "banana=2",
                "CHERRY=3"
        ));

        // --------------------------------------------------------------------
        // Scenario 2 – duplicate keys with different case
        // --------------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> dupMap = new CaseInsensitiveMap<>();
        dupMap.put("Key", 10);   // first insertion defines the original key
        dupMap.put("kEy", 20);   // same logical key, value overwritten

        List<String> dupEntries = new ArrayList<>();
        dupMap.forEach((k, v) -> dupEntries.add(k + "=" + v));

        // Only one entry should be present, with the original key from the
        // first insertion and the latest value.
        assertEquals(1, dupEntries.size());
        assertEquals("Key=20", dupEntries.get(0));
    }
}

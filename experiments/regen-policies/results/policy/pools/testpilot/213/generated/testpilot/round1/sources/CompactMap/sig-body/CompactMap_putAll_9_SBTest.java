package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#putAll(java.util.Map)}.
 */
public class CompactMap_putAll_9_SBTest {

    @Test
    public void testPutAll() {
        // --------------------------------------------------------------------
        // 1. Normal map – entries should be added and put() must be invoked.
        // --------------------------------------------------------------------
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        // Spy on a fresh CompactMap to verify internal put calls.
        CompactMap<String, Integer> spyMap = Mockito.spy(new CompactMap<>());

        // Execute the method under test.
        spyMap.putAll(source);

        // Verify that put was called exactly once per entry.
        Mockito.verify(spyMap, Mockito.times(source.size()))
               .put(Mockito.anyString(), Mockito.anyInt());

        // Verify that the map now contains all entries.
        assertEquals("Map size after putAll", source.size(), spyMap.size());
        for (Map.Entry<String, Integer> e : source.entrySet()) {
            assertTrue("Key present after putAll: " + e.getKey(), spyMap.containsKey(e.getKey()));
            assertEquals("Value matches for key " + e.getKey(),
                         e.getValue(), spyMap.get(e.getKey()));
        }

        // --------------------------------------------------------------------
        // 2. Empty map – should be a no‑op, size unchanged, no put calls.
        // --------------------------------------------------------------------
        int sizeBeforeEmpty = spyMap.size();
        spyMap.putAll(Collections.emptyMap());

        // No additional put calls should have been made.
        Mockito.verify(spyMap, Mockito.times(source.size()))
               .put(Mockito.anyString(), Mockito.anyInt());

        assertEquals("Size unchanged after empty putAll", sizeBeforeEmpty, spyMap.size());

        // --------------------------------------------------------------------
        // 3. Null map – should be a no‑op, size unchanged, no put calls.
        // --------------------------------------------------------------------
        int sizeBeforeNull = spyMap.size();
        spyMap.putAll(null);

        // Still no extra put calls.
        Mockito.verify(spyMap, Mockito.times(source.size()))
               .put(Mockito.anyString(), Mockito.anyInt());

        assertEquals("Size unchanged after null putAll", sizeBeforeNull, spyMap.size());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll(Map<? extends K, ? extends V>)} method of {@link CompactMap}.
 */
public class CompactMap_putAll_8_SBTest {

    @Test
    public void testPutAll() {
        // ------------------------------------------------------------
        // 1. Normal map – entries should be added and internal put() called.
        // ------------------------------------------------------------
        CompactMap<String, Integer> spyMap = Mockito.spy(new CompactMap<>());
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);

        spyMap.putAll(source);

        // Verify size and contents
        assertEquals("Map should contain two entries after putAll", 2, spyMap.size());
        assertThat(spyMap.get("alpha"), Matchers.is(1));
        assertThat(spyMap.get("beta"), Matchers.is(2));

        // Verify that put() was invoked for each entry
        Mockito.verify(spyMap).put("alpha", 1);
        Mockito.verify(spyMap).put("beta", 2);

        // ------------------------------------------------------------
        // 2. Null map – should be a no‑op and must not invoke put().
        // ------------------------------------------------------------
        Mockito.reset(spyMap);          // clear previous interactions
        spyMap.clear();                 // ensure map is empty before the call
        spyMap.putAll(null);            // invoke with null

        assertTrue("Map should remain empty after putAll(null)", spyMap.isEmpty());
        // No put() calls should have happened
        Mockito.verify(spyMap, Mockito.never()).put(Mockito.any(), Mockito.any());

        // ------------------------------------------------------------
        // 3. Empty map – also a no‑op; no put() calls expected.
        // ------------------------------------------------------------
        Mockito.reset(spyMap);
        spyMap.clear();
        Map<String, Integer> empty = new HashMap<>();
        spyMap.putAll(empty);

        assertTrue("Map should remain empty after putAll(empty)", spyMap.isEmpty());
        Mockito.verify(spyMap, Mockito.never()).put(Mockito.any(), Mockito.any());
    }
}

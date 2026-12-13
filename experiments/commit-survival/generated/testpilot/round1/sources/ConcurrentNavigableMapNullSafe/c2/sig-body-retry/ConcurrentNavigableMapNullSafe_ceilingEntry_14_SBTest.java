package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#ceilingEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_ceilingEntry_14_SBTest {

    @Test
    public void testCeilingEntry() {
        // Create a null‑safe concurrent navigable map backed by a real ConcurrentSkipListMap
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<String, Integer>());

        // Populate the map with a few entries
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);

        // 1. Exact match – the ceiling of an existing key is that key itself
        Map.Entry<String, Integer> entryA = map.ceilingEntry("a");
        assertNotNull("Ceiling entry for \"a\" should not be null", entryA);
        assertThat(entryA.getKey(), is("a"));
        assertThat(entryA.getValue(), is(1));

        // 2. Non‑existent key – the smallest key greater than the supplied key is returned
        Map.Entry<String, Integer> entryB = map.ceilingEntry("b");
        assertNotNull("Ceiling entry for \"b\" should not be null", entryB);
        assertThat(entryB.getKey(), is("c"));
        assertThat(entryB.getValue(), is(3));

        // 3. Key greater than any entry – should return null
        Map.Entry<String, Integer> entryF = map.ceilingEntry("f");
        assertNull("Ceiling entry for \"f\" should be null because no higher key exists", entryF);

        // 4. Null key – the implementation masks null as the lowest possible key,
        //    therefore the ceiling of null should be the first entry in the map.
        Map.Entry<String, Integer> entryNull = map.ceilingEntry(null);
        assertNotNull("Ceiling entry for null should not be null", entryNull);
        assertThat(entryNull.getKey(), is("a"));
        assertThat(entryNull.getValue(), is(1));
    }
}

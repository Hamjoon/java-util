package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#ceilingEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_ceilingEntry_14_SBTest {

    @Test
    public void testCeilingEntry() {
        // Create a ConcurrentNavigableMapNullSafe that wraps a fresh ConcurrentSkipListMap
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<String, Integer>(new ConcurrentSkipListMap<String, Integer>());

        // Populate the map with a null key and a few regular keys
        map.put(null, 0);
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);

        // 1. Ceiling of null should be the entry with the null key itself
        Map.Entry<String, Integer> entryNull = map.ceilingEntry(null);
        assertNotNull("Ceiling entry for null key should not be null", entryNull);
        assertThat(entryNull.getKey(), Matchers.nullValue());
        assertThat(entryNull.getValue(), Matchers.equalTo(0));

        // 2. Ceiling of "b" should be the entry with key "c"
        Map.Entry<String, Integer> entryB = map.ceilingEntry("b");
        assertNotNull("Ceiling entry for \"b\" should not be null", entryB);
        assertThat(entryB.getKey(), Matchers.equalTo("c"));
        assertThat(entryB.getValue(), Matchers.equalTo(3));

        // 3. Ceiling of "d" should be the entry with key "e"
        Map.Entry<String, Integer> entryD = map.ceilingEntry("d");
        assertNotNull("Ceiling entry for \"d\" should not be null", entryD);
        assertThat(entryD.getKey(), Matchers.equalTo("e"));
        assertThat(entryD.getValue(), Matchers.equalTo(5));

        // 4. Ceiling of a key greater than any present key should be null
        Map.Entry<String, Integer> entryZ = map.ceilingEntry("z");
        assertNull("Ceiling entry for \"z\" should be null because it exceeds all keys", entryZ);
    }
}

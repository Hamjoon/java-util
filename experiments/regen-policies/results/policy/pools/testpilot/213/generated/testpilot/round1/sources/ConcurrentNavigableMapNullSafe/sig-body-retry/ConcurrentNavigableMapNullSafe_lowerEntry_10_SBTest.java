package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableMapNullSafe_lowerEntry_10_SBTest {

    @Test
    public void testLowerEntry() {
        // Create a ConcurrentNavigableMapNullSafe wrapping a natural‑ordering ConcurrentSkipListMap
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(
                new ConcurrentSkipListMap<String, Integer>()
        );

        // Populate the map with three entries
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // lowerEntry for a key that has a predecessor
        Entry<String, Integer> lowerB = map.lowerEntry("b");
        assertNotNull("lowerEntry(\"b\") should not be null", lowerB);
        assertThat(lowerB.getKey(), is("a"));
        assertThat(lowerB.getValue(), is(1));

        // lowerEntry for the smallest key should be null
        Entry<String, Integer> lowerA = map.lowerEntry("a");
        assertNull("lowerEntry(\"a\") should be null because there is no smaller key", lowerA);

        // lowerEntry for a null key – the NullSafe wrapper masks null to a sentinel that is
        // considered lower than any real key, therefore there is no entry lower than it.
        Entry<String, Integer> lowerNull = map.lowerEntry(null);
        assertNull("lowerEntry(null) should be null because null is treated as the lowest possible key", lowerNull);
    }
}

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
        // Create a null‑safe navigable map backed by a ConcurrentSkipListMap
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<String, Integer>());

        // Populate the map with a few entries
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // lowerEntry for a middle key should return the immediate predecessor
        Entry<String, Integer> lowerB = map.lowerEntry("b");
        assertNotNull("lowerEntry(\"b\") should not be null", lowerB);
        assertThat(lowerB.getKey(), is("a"));
        assertThat(lowerB.getValue(), is(1));

        // lowerEntry for the highest key should return the previous entry
        Entry<String, Integer> lowerC = map.lowerEntry("c");
        assertNotNull("lowerEntry(\"c\") should not be null", lowerC);
        assertThat(lowerC.getKey(), is("b"));
        assertThat(lowerC.getValue(), is(2));

        // lowerEntry for the lowest key should return null
        assertNull("lowerEntry(\"a\") should be null because there is no lower key", map.lowerEntry("a"));

        // lowerEntry for a key that does not exist but is greater than the highest key
        Entry<String, Integer> lowerD = map.lowerEntry("d");
        assertNotNull("lowerEntry(\"d\") should return the highest entry", lowerD);
        assertThat(lowerD.getKey(), is("c"));
        assertThat(lowerD.getValue(), is(3));

        // lowerEntry for a null key – the wrapper masks null to a sentinel that sorts before all real keys,
        // therefore there is no entry lower than it.
        assertNull("lowerEntry(null) should be null because null is treated as the lowest possible key", map.lowerEntry(null));
    }
}

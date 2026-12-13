package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map.Entry;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableMapNullSafe_floorEntry_12_SBTest {

    @Test
    public void testFloorEntry() {
        // Create a null‑safe concurrent navigable map and populate it with a mixture
        // of normal keys and a null key.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put(null, 0);   // the wrapper should accept a null key

        // 1. Exact match – the entry for the supplied key should be returned.
        Entry<String, Integer> eExact = map.floorEntry("b");
        assertThat(eExact, notNullValue());
        assertThat(eExact.getKey(), is("b"));
        assertThat(eExact.getValue(), is(2));

        // 2. Key that falls between two existing keys – the greatest key ≤ supplied key.
        Entry<String, Integer> eBetween = map.floorEntry("bb"); // between "b" and "c"
        assertThat(eBetween, notNullValue());
        assertThat(eBetween.getKey(), is("b"));
        assertThat(eBetween.getValue(), is(2));

        // 3. Smallest key – should return the entry for that key.
        Entry<String, Integer> eSmallest = map.floorEntry("a");
        assertThat(eSmallest, notNullValue());
        assertThat(eSmallest.getKey(), is("a"));
        assertThat(eSmallest.getValue(), is(1));

        // 4. Key lower than any existing non‑null key – should return null (no floor entry).
        Entry<String, Integer> eBelowAll = map.floorEntry("0");
        assertThat(eBelowAll, nullValue());

        // 5. Null key – the wrapper treats null as a legitimate key, so floorEntry(null)
        //    must return the entry whose key is null.
        Entry<String, Integer> eNull = map.floorEntry(null);
        assertThat(eNull, notNullValue());
        assertThat(eNull.getKey(), nullValue());
        assertThat(eNull.getValue(), is(0));
    }
}

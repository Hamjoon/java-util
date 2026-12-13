package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableMapNullSafe_ceilingEntry_14_SBUTest {

    @Test
    public void testCeilingEntry() {
        // Create a null‑safe concurrent navigable map and populate it.
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");
        // also add a null key entry – the wrapper should handle it safely.
        map.put(null, "nullVal");

        // 1. key lower than the smallest non‑null key (but > null) → should return the entry for key 1
        Map.Entry<Integer, String> e = map.ceilingEntry(0);
        assertNotNull("ceilingEntry(0) should not be null", e);
        assertThat(e.getKey(), is(1));
        assertThat(e.getValue(), is("one"));

        // 2. key exactly equal to an existing key → should return that entry
        e = map.ceilingEntry(3);
        assertNotNull(e);
        assertThat(e.getKey(), is(3));
        assertThat(e.getValue(), is("three"));

        // 3. key between two existing keys → should return the next higher entry
        e = map.ceilingEntry(2);
        assertNotNull(e);
        assertThat(e.getKey(), is(3));
        assertThat(e.getValue(), is("three"));

        // 4. key greater than the greatest key → because a null key is stored,
        //    the implementation returns the null‑key entry as the ceiling.
        e = map.ceilingEntry(6);
        assertNotNull("ceilingEntry(6) should return the null‑key entry when a null key is present", e);
        assertNull("The key of the ceiling entry for 6 should be null", e.getKey());
        assertThat(e.getValue(), is("nullVal"));

        // 5. null key – because we inserted a null key, the ceiling of null must be that entry
        e = map.ceilingEntry(null);
        assertNotNull(e);
        assertNull("The key of the ceiling entry for null should be null", e.getKey());
        assertThat(e.getValue(), is("nullVal"));

        // 6. remove the null key and ask for ceiling(null) again – now it should return the first non‑null entry
        map.remove(null);
        e = map.ceilingEntry(null);
        assertNotNull(e);
        assertThat(e.getKey(), is(1));
        assertThat(e.getValue(), is("one"));

        // 7. after removing the null key, ceilingEntry(6) should now be null
        e = map.ceilingEntry(6);
        assertNull("ceilingEntry(6) should be null after the null key is removed", e);
    }
}
